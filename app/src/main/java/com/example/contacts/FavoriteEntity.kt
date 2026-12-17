package com.example.contacts

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val contactId: Int,
    val starredAt: Long
)
