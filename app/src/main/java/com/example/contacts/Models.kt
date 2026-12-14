package com.example.contacts

import retrofit2.Call
import retrofit2.http.GET

data class UserDto(
    val id: Int,
    val name: String,
    val phone: String
)
interface UsersApi {
    @GET("users")
    fun getUsers(): Call<List<UserDto>>
}