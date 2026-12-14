package com.example.contacts

data class Contact(
    val id: Int,
    val name: String,
    val phone: String,
    val isFavorite: Boolean = false
)