package com.example.contacts

import android.util.Log
import androidx.lifecycle.ViewModel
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

class ContactsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    private var originalContacts = emptyList<Contact>()
    private var searchQuery = ""
    private var searchJob: Job? = null
    private var isSorted = false
    var showFavoritesOnly = false
val uiState: StateFlow<ContactsUiState> = _uiState
    init {
        loadContacts()
    }

    fun search(query: String) {
        searchQuery = query
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(300.milliseconds)

            val found = originalContacts.filter {
                it.name.contains(searchQuery, ignoreCase = true)
            }

            _uiState.value = ContactsUiState.Success(found)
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
                        originalContacts
                    }
                }

                isSorted = !isSorted
                _uiState.value = ContactsUiState.Success(result)
            }
        }
    }
    fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = ContactsUiState.Loading
            try {
                val users = ApiClient.api.getUsers()
                Log.d("Thread", "getUsers() called")
                val contacts = users.map { Contact(id = it.id, name = it.name, phone = it.phone) }
                originalContacts = contacts
                _uiState.value = ContactsUiState.Success(contacts)
            } catch (e: HttpException) {
                _uiState.value = ContactsUiState.Error("Server answered ${e.code()}")

            } catch (e: IOException) {
                _uiState.value = ContactsUiState.Error("No connection. Check your internet.")
            }
        }
    }
    fun toggleFavorite(contact: Contact) {
        originalContacts = originalContacts.map {
            if (it.id == contact.id) {
                it.copy(isFavorite = !it.isFavorite)
            } else {
                it
            }
        }
        val updatedList = originalContacts.filter {it.name.contains(searchQuery, ignoreCase = true)}
        _uiState.value = ContactsUiState.Success(updatedList)
    }

    fun toggleFavoritesFilter() {
        showFavoritesOnly = !showFavoritesOnly

        val filteredContacts = originalContacts.filter { contact ->
            (!showFavoritesOnly || contact.isFavorite) &&
                    contact.name.contains(searchQuery, ignoreCase = true)
        }

        _uiState.value = ContactsUiState.Success(filteredContacts)
    }
}