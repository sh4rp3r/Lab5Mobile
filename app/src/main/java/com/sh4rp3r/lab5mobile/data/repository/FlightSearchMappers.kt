package com.sh4rp3r.lab5mobile.data.repository

import com.sh4rp3r.lab5mobile.data.local.entity.AirportEntity
import com.sh4rp3r.lab5mobile.data.local.model.FavoriteFlightLocal
import com.sh4rp3r.lab5mobile.data.local.model.FlightRouteLocal
import com.sh4rp3r.lab5mobile.domain.model.Airport
import com.sh4rp3r.lab5mobile.domain.model.FavoriteFlight
import com.sh4rp3r.lab5mobile.domain.model.Flight

fun AirportEntity.toDomain(): Airport {
    return Airport(
        id = id,
        name = name,
        iataCode = iataCode,
        passengers = passengers
    )
}

fun FlightRouteLocal.toDomain(): Flight {
    return Flight(
        flightId = "$departureCode-$arrivalCode",
        departureAirportId = departureAirportId,
        departureCode = departureCode,
        departureName = departureName,
        arrivalAirportId = arrivalAirportId,
        arrivalCode = arrivalCode,
        arrivalName = arrivalName,
        isFavorite = favoriteId != null
    )
}

fun FavoriteFlightLocal.toDomain(): FavoriteFlight {
    return FavoriteFlight(
        id = favoriteId,
        departureCode = departureCode,
        destinationCode = destinationCode,
        departureName = departureName,
        destinationName = destinationName
    )
}
