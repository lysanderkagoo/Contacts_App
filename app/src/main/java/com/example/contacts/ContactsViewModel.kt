package com.example.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class ContactsViewModel(
    private val repository: ContactsRepository,
    private val searchStore: SearchStore
) : ViewModel() {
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
                allContacts = repository.getContacts()
                updateFavoriteCount()
                _uiState.value = ContactsUiState.Success(filtered())
            } catch (e: HttpException) {
                _uiState.value = ContactsUiState.Error("Server answered ${e.code()}")
            } catch (_: IOException) {
                _uiState.value = ContactsUiState.Error("No connection. Check your internet.")
            }
        }
    }

    private suspend fun updateFavoriteCount() {
        _favoriteCount.value = repository.getFavoriteCount()
    }

    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch {
            val starred = !contact.isFavorite
            repository.setFavorite(contact.id, starred)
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

    fun saveSearch(text: String) {
        viewModelScope.launch {
            searchStore.save(text)
        }
    }

    suspend fun savedSearch(): String {
        return searchStore.lastSearch.first()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ContactsApp
                ContactsViewModel(app.container.contactsRepository, app.container.searchStore)
            }
        }
    }

}