package com.example.cinema.lab40.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MovieEntity::class, SessionEntity::class, UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CinemaDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun sessionDao(): SessionDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: CinemaDatabase? = null

        fun get(context: Context): CinemaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDatabase::class.java,
                    "cinema.db"
                ).build().also { INSTANCE = it }
            }
    }
}