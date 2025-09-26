package com.cinemania.data.repository

import android.util.Log
import com.cinemania.data.database.ApiClient
import com.cinemania.data.database.DatabaseApp
import com.cinemania.data.model.CreateUserRequest
import com.cinemania.data.model.UpdateUserRequest
import com.cinemania.data.model.User
import com.cinemania.data.model.UserMovieOverride
import com.cinemania.util.LocalDbProvider

class RepositoryApi(private val useLocalDb: Boolean = true) {

    private val api = ApiClient.api

    private val db by lazy {
        try {
            val ctx = LocalDbProvider.context ?: throw IllegalStateException("LocalDbProvider not initialized")
            DatabaseApp.getDatabase(ctx)
        } catch (e: Exception) {
            Log.w("RepositoryApi", "No DB available: ${e.message}")
            null
        }
    }

    // Obtener usuarios: intentar remoto, si falla usar local
    suspend fun fetchUsers(): List<User> {
        return try {
            val resp = api.getUsers()
            // persistir localmente
            try {
                db?.userDao()?.insertAll(resp)
            } catch (e: Exception) {
                Log.w("RepositoryApi", "fetchUsers: no se pudo guardar en DB: ${e.message}")
            }
            resp
        } catch (e: Exception) {
            Log.w("RepositoryApi", "fetchUsers: API failed, using local DB: ${e.message}")
            db?.userDao()?.getAll() ?: emptyList()
        }
    }

    // Crear usuario: intentar API y guardar local si OK, fallback a insertar local
    suspend fun addUser(email: String, password: String, movies: List<UserMovieOverride>? = null): User {
        return try {
            val created = api.createUser(CreateUserRequest(email, password, movies))
            try { db?.userDao()?.insert(created) } catch (e: Exception) { Log.w("RepositoryApi","addUser: save local failed: ${e.message}") }
            created
        } catch (e: Exception) {
            // fallback: crear localmente con id generado
            val local = User(id = System.currentTimeMillis().toString(), email = email, password = password, movies = (movies ?: emptyList()).map { um ->
                // map override to UserMovie (default false if null)
                com.cinemania.data.model.UserMovie(movieId = um.movieId, favorite = um.favorite == true, watchlist = um.watchlist == true)
            })
            db?.userDao()?.insert(local)
            local
        }
    }

    suspend fun fetchMovies() = try {
        val resp = api.getMovies()
        try { db?.movieDao()?.insertAll(resp) } catch (e: Exception) { Log.w("RepositoryApi","fetchMovies: save local failed: ${e.message}") }
        resp
    } catch (e: Exception) {
        Log.w("RepositoryApi", "fetchMovies: API failed, using local DB: ${e.message}")
        db?.movieDao()?.getAll() ?: emptyList()
    }

    suspend fun fetchMovie(id: String) = try {
        api.getMovie(id)
    } catch (e: Exception) {
        Log.w("RepositoryApi", "fetchMovie: API failed, using local DB: ${e.message}")
        db?.movieDao()?.getById(id)
    }

    // Actualizar usuario: enviar solo campos opcionales (movies overrides) en UpdateUserRequest
    suspend fun updateUser(user: User) : User {
        val overrides: List<UserMovieOverride>? = user.movies.map { um ->
            UserMovieOverride(movieId = um.movieId, favorite = um.favorite, watchlist = um.watchlist)
        }
        val body = UpdateUserRequest(email = user.email, password = user.password, movies = overrides)
        return try {
            val server = api.updateUser(user.id, body)
            // persistir en local
            try { db?.userDao()?.insert(server) } catch (e: Exception) { Log.w("RepositoryApi","updateUser: save local failed: ${e.message}") }
            server
        } catch (e: Exception) {
            Log.w("RepositoryApi", "updateUser: API failed, updating local only: ${e.message}")
            db?.userDao()?.insert(user)
            user
        }
    }

    // Enviar únicamente overrides de movies para actualizar el usuario (más eficiente)
    suspend fun updateUserMovies(userId: String, overrides: List<UserMovieOverride>): User {
        val body = UpdateUserRequest(movies = overrides)
        try {
            Log.d("RepositoryApi", "updateUserMovies: userId=$userId body=${body}")
            val resp = api.updateUser(userId, body)
            // guardar respuesta en local
            try { db?.userDao()?.insert(resp) } catch (e: Exception) { Log.w("RepositoryApi","updateUserMovies: save local failed: ${e.message}") }
            Log.d("RepositoryApi", "updateUserMovies: response=${resp}")
            return resp
        } catch (e: Exception) {
            Log.w("RepositoryApi", "updateUserMovies: error calling API, applying overrides locally", e)
            // aplicar overrides sobre la versión local
            val localUser = db?.userDao()?.getById(userId)
            if (localUser != null) {
                val merged = localUser.copy(movies = localUser.movies.map { lm ->
                    val o = overrides.firstOrNull { it.movieId == lm.movieId }
                    if (o == null) lm else lm.copy(favorite = o.favorite ?: lm.favorite, watchlist = o.watchlist ?: lm.watchlist)
                })
                db?.userDao()?.insert(merged)
                return merged
            }
            throw e
        }
    }
}