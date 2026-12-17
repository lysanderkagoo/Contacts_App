package com.example.contacts

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class ContactsViewModel(application: Application) :
    AndroidViewModel(application) {
    private val favoriteDao = AppDatabase.get(application).favoriteDao() // NEW
    private val _uiState = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    val uiState: StateFlow<ContactsUiState> = _uiState
    private var allContacts: List<Contact> = emptyList()
    private var query = ""
    private var searchJob: Job? = null
    var showFavoritesOnly = false
    private var isSorted = false
    private val _favoriteCount = MutableStateFlow(0)
    val favoriteCount: StateFlow<Int> = _favoriteCount
    init {
        loadContacts()
        viewModelScope.launch {
            updateFavoriteCount()
        }
    }
    fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = ContactsUiState.Loading
            try {
                val users = ApiClient.api.getUsers()
                val starredIds = favoriteDao.getAllIds() // NEW:  the saved stars

                allContacts = users.map {
                    Contact(
                        id = it.id,
                        name = it.name,
                        phone = it.phone,
                        isFavorite = it.id in starredIds // NEW
                    )
                }
                _uiState.value = ContactsUiState.Success(filtered())
            } catch (e: HttpException) {
                _uiState.value = ContactsUiState.Error("Server answered ${e.code()}")
            } catch (e: IOException) {
                _uiState.value = ContactsUiState.Error("No connection. Check your internet.")
            }
        }
    }
    private suspend fun updateFavoriteCount() {
        _favoriteCount.value = favoriteDao.count()
    }
    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch {
            val starred = !contact.isFavorite
            if (starred) { // NEW: save it
                favoriteDao.add(FavoriteEntity(contactId = contact.id, starredAt = System.currentTimeMillis()))
            } else {
                favoriteDao.remove(FavoriteEntity(contactId = contact.id, starredAt = 0))
            }
            allContacts = allContacts.map {
                if (it.id == contact.id) it.copy(isFavorite = starred)
                else it
            }
            updateFavoriteCount()
            _uiState.value = ContactsUiState.Success(filtered())
        }
    }
    fun search(newQuery: String) {
        query = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300.milliseconds)
            if (_uiState.value is ContactsUiState.Success) {
                _uiState.value = ContactsUiState.Success(filtered())
            }
        }
    }
    fun sortByName() {
        val currentState = _uiState.value

        if (currentState is ContactsUiState.Success) {
            viewModelScope.launch {
                val result = withContext(Dispatchers.Default) {
                    if (!isSorted) {
                        currentState.contacts.sortedBy { it.name.lowercase() }
                    } else {
                        allContacts
                    }
                }

                isSorted = !isSorted
                _uiState.value = ContactsUiState.Success(result)
            }
        }
    }
    fun toggleFavoritesFilter() {
        showFavoritesOnly = !showFavoritesOnly

        val filteredContacts = allContacts.filter { contact ->
            (!showFavoritesOnly || contact.isFavorite) &&
                    contact.name.contains(query, ignoreCase = true)
        }

        _uiState.value = ContactsUiState.Success(filteredContacts)
    }
    private fun filtered(): List<Contact> =
        allContacts.filter { it.name.contains(query, ignoreCase = true) }
}