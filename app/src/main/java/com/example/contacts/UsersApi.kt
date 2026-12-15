package com.example.contacts

import retrofit2.http.GET
import retrofit2.http.Query

data class UserDto(
    val id: Int,
    val name: String,
    val phone: String
)
data class PostDto(
    val id:Int,
    val title: String
)
interface UsersApi {
    @GET("users")
    suspend fun getUsers(): List<UserDto>
    @GET("posts")
    suspend fun getPosts(@Query("userId")userId: Int): List<PostDto>
}