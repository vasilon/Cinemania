package com.cinemania.data.repository

import android.util.Log
import com.cinemania.data.database.ApiClient
import com.cinemania.data.model.CreateUserRequest
import com.cinemania.data.model.UpdateUserRequest
import com.cinemania.data.model.User
import com.cinemania.data.model.UserMovieOverride

class RepositoryApi {

    private val api = ApiClient.api

    suspend fun fetchUsers() = api.getUsers()
    suspend fun addUser(email: String, password: String, movies: List<UserMovieOverride>? = null) =
        api.createUser(CreateUserRequest(email, password, movies))
    suspend fun fetchMovies() = api.getMovies()
    suspend fun fetchMovie(id: String) = api.getMovie(id)

    // Actualizar usuario: enviar solo campos opcionales (movies overrides) en UpdateUserRequest
    suspend fun updateUser(user: User) : User {
        val overrides: List<UserMovieOverride>? = user.movies.map { um ->
            UserMovieOverride(movieId = um.movieId, favorite = um.favorite, watchlist = um.watchlist)
        }
        val body = UpdateUserRequest(email = user.email, password = user.password, movies = overrides)
        return api.updateUser(user.id, body)
    }

    // Enviar únicamente overrides de movies para actualizar el usuario (más eficiente)
    suspend fun updateUserMovies(userId: String, overrides: List<UserMovieOverride>): User {
        val body = UpdateUserRequest(movies = overrides)
        try {
            Log.d("RepositoryApi", "updateUserMovies: userId=$userId body=${body}")
            val resp = api.updateUser(userId, body)
            Log.d("RepositoryApi", "updateUserMovies: response=${resp}")
            return resp
        } catch (e: Exception) {
            Log.w("RepositoryApi", "updateUserMovies: error calling API", e)
            throw e
        }
    }
}