package com.example.cinema.lab44.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MovieEntity::class, SessionEntity::class, UserEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CinemaDatabase44 : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun sessionDao(): SessionDao
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile private var INSTANCE: CinemaDatabase44? = null

        fun get(context: Context): CinemaDatabase44 =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDatabase44::class.java,
                    "cinema44.db"
                ).build().also { INSTANCE = it }
            }
    }
}