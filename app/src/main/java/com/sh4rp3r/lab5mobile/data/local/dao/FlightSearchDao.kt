package com.sh4rp3r.lab5mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sh4rp3r.lab5mobile.data.local.entity.AirportEntity
import com.sh4rp3r.lab5mobile.data.local.entity.FavoriteFlightEntity
import com.sh4rp3r.lab5mobile.data.local.model.FavoriteFlightLocal
import com.sh4rp3r.lab5mobile.data.local.model.FlightRouteLocal
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightSearchDao {
    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%'
        ORDER BY passengers DESC
        LIMIT 15
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query(
        """
        SELECT
            departure.id AS departureAirportId,
            departure.iata_code AS departureCode,
            departure.name AS departureName,
            destination.id AS arrivalAirportId,
            destination.iata_code AS arrivalCode,
            destination.name AS arrivalName,
            favorite.id AS favoriteId
        FROM airport AS departure
        CROSS JOIN airport AS destination
        LEFT JOIN favorite
            ON favorite.departure_code = departure.iata_code
            AND favorite.destination_code = destination.iata_code
        WHERE departure.iata_code = :departureCode
            AND destination.iata_code != :departureCode
        ORDER BY destination.passengers DESC
        """
    )
    fun observeFlightsFromAirport(departureCode: String): Flow<List<FlightRouteLocal>>

    @Query(
        """
        SELECT
            favorite.id AS favoriteId,
            favorite.departure_code AS departureCode,
            favorite.destination_code AS destinationCode,
            departure.name AS departureName,
            destination.name AS destinationName
        FROM favorite
        INNER JOIN airport AS departure ON departure.iata_code = favorite.departure_code
        INNER JOIN airport AS destination ON destination.iata_code = favorite.destination_code
        ORDER BY favorite.id DESC
        """
    )
    fun observeFavoriteFlights(): Flow<List<FavoriteFlightLocal>>

    @Query(
        """
        SELECT id FROM favorite
        WHERE departure_code = :departureCode AND destination_code = :destinationCode
        LIMIT 1
        """
    )
    suspend fun findFavoriteId(departureCode: String, destinationCode: String): Int?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favoriteFlight: FavoriteFlightEntity)

    @Query("DELETE FROM favorite WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)

    @Query("DELETE FROM favorite WHERE departure_code = :departureCode AND destination_code = :destinationCode")
    suspend fun deleteFavoriteByRoute(departureCode: String, destinationCode: String)
}
