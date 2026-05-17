package com.sh4rp3r.lab5mobile.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sh4rp3r.lab5mobile.data.local.dao.FlightSearchDao
import com.sh4rp3r.lab5mobile.data.local.entity.AirportEntity
import com.sh4rp3r.lab5mobile.data.local.entity.FavoriteFlightEntity

@Database(
    entities = [
        AirportEntity::class,
        FavoriteFlightEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FlightSearchDatabase : RoomDatabase() {
    abstract fun flightSearchDao(): FlightSearchDao

    companion object {
        @Volatile
        private var instance: FlightSearchDatabase? = null

        fun getDatabase(context: Context): FlightSearchDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    FlightSearchDatabase::class.java,
                    "flight_search.db"
                )
                    .createFromAsset("flight_search.db")
                    .build()
                    .also { instance = it }
            }
        }
    }
}
