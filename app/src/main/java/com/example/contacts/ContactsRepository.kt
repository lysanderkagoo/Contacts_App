package com.example.contacts

class ContactsRepository(
    private val api: UsersApi,
    private val favoriteDao: FavoriteDao
) {
    // Every contact, each with its saved star
    suspend fun getContacts(): List<Contact> {
        val users = api.getUsers()
        val starredIds = favoriteDao.getAllIds()
        return users.map {
            Contact(
                id = it.id,
                name = it.name,
                phone = it.phone,
                isFavorite = it.id in starredIds
            )
        }
    }
    // Save a star, or remove it
    suspend fun setFavorite(contactId: Int, starred: Boolean) {
        if (starred) {
            favoriteDao.add(FavoriteEntity(
                contactId = contactId,
                starredAt = System.currentTimeMillis()
            ))
        } else {
            favoriteDao.remove(FavoriteEntity(
                contactId = contactId,
                starredAt = System.currentTimeMillis()
            ))
        }
    }
    suspend fun getFavoriteCount(): Int{
        return  favoriteDao.count()
    }
}
