package com.example.avtopark.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BusEntity::class,
        RouteEntity::class,
        DriverEntity::class,
        DriverRouteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AvtoparkDatabase : RoomDatabase() {

    abstract fun busDao(): BusDao
    abstract fun routeDao(): RouteDao
    abstract fun driverDao(): DriverDao
    abstract fun seedDao(): SeedDao

    companion object {
        @Volatile
        private var instance: AvtoparkDatabase? = null

        fun get(context: Context): AvtoparkDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AvtoparkDatabase::class.java,
                    "avtopark.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
