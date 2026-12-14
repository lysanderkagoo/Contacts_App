package com.example.contacts

object SampleData {
    private val names = listOf(
        "Asha", "Bala", "Chitra", "Deepak", "Elan",
        "Farah", "Gokul", "Hema", "Imran", "Jason"
    )
    val contacts: List<Contact> = (1..50).map { i ->
        Contact(
            id = i,
            name = "${names[(i - 1) % names.size]} $i",
            phone = if (i % 5 == 0) "" else "98400 ${10000 + i}",
            isFavorite = i % 7 == 0
        )
    }

}