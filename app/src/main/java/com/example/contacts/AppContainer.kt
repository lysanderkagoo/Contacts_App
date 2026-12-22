package com.example.contacts

import android.content.Context
import android.util.Log

class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)
    val contactsRepository: ContactsRepository = NetworkContactsRepository(
        api = ApiClient.api,
        favoriteDao = database.favoriteDao()
    )
//    val contactsRepository: ContactsRepository = FakeContactsRepository()  -- fake contacts repository
    val searchStore = SearchStore(context)

    init { Log.d("Container", "built") }
}