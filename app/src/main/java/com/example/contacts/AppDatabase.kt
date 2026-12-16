package com.example.contacts

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    companion object {
        private var instance: AppDatabase? = null
        // One database for the whole app, opened the first time it's needed
        fun get(context: Context): AppDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(context.applicationContext,
                    AppDatabase::class.java,
                    "contacts.db" // the file's name on the phone
                ).build()
            }
            return instance!!
        }
    }
}