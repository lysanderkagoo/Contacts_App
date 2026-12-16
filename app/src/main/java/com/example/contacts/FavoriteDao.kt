package com.example.contacts

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoriteDao {
    // Read: the ids of every starred contact
    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun count(): Int
    @Query("SELECT contactId FROM favorites")
    suspend fun getAllIds(): List<Int>
    // Add a row. If it's already there, do nothing.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(favorite: FavoriteEntity)
    // Remove the row with the same contactId
    @Delete
    suspend fun remove(favorite: FavoriteEntity)
}