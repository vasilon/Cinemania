package com.cinemania.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cinemania.data.model.Movie
import com.cinemania.data.model.User


@Database(entities = [Movie::class, User::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class DatabaseApp : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: DatabaseApp? = null

        fun getDatabase(context: android.content.Context): DatabaseApp {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseApp::class.java,
                    "cinemania_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}