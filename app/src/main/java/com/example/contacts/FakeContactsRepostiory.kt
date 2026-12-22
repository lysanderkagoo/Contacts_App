package com.example.contacts

import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakeContactsRepository : ContactsRepository {
    override suspend fun getContacts(): List<Contact> {
        delay(5000.milliseconds)
        // pretend the internet is slow, so you can see the spinner
        return contList

    //        return (1..200).map { Contact(id = it, name = "Person $it", phone = "$it") }
//        listOf()  -- part 3 exercises
    }

    override suspend fun setFavorite(contactId: Int, starred: Boolean) {
        val index = contList.indexOfFirst { it.id == contactId }
        if (index != -1){
            contList[index] = contList[index].copy(isFavorite = starred)
        }
    }

    override suspend fun getFavoriteCount() = 1
    val contList = mutableListOf<Contact>(
        Contact(id = 1, name = "Asha Rao", phone = "98450 11111"),
        Contact(id = 2, name = "Ben Thomas", phone = "98450 22222"),
        Contact(id = 3, name = "Chitra Iyer", phone = "98450 33333",
            isFavorite = true))
}