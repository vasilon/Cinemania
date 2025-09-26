package com.cinemania.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val email: String,
    val password: String?,
    val movies: List<UserMovie>
)


data class CreateUserRequest(
    val email: String,
    val password: String,
    val movies: List<UserMovieOverride>? = null
)

// Request para actualizar usuario: campos opcionales (se usan como overrides en el servidor)
data class UpdateUserRequest(
    val email: String? = null,
    val password: String? = null,
    val movies: List<UserMovieOverride>? = null
)
