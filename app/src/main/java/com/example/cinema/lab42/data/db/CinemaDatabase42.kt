package com.example.cinema.lab42.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MovieEntity::class, SessionEntity::class, UserEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CinemaDatabase42 : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun sessionDao(): SessionDao
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile private var INSTANCE: CinemaDatabase42? = null

        fun get(context: Context): CinemaDatabase42 =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDatabase42::class.java,
                    "cinema42.db"
                ).build().also { INSTANCE = it }
            }
    }
}