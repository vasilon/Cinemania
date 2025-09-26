package com.cinemania.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinemania.data.model.Movie
import com.cinemania.data.model.User
import com.cinemania.data.model.UserMovie
import com.cinemania.data.model.UserMovieOverride
import com.cinemania.data.repository.RepositoryApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

// Evento simple para la UI (snackbar)
data class UiEvent(val message: String, val isError: Boolean = false)

class ApiViewModel (private val repo: RepositoryApi = RepositoryApi()
) : ViewModel() {

    val users = MutableStateFlow<List<User>>(emptyList())
    val movies = MutableStateFlow<List<Movie>>(emptyList())
    val selectedMovie = MutableStateFlow<Movie?>(null)

    // Usuario autenticado y su lista de UserMovie
    val currentUser = MutableStateFlow<User?>(null)
    val userMovies = MutableStateFlow<List<UserMovie>>(emptyList())

    // Eventos UI (snackbars)
    val events = MutableSharedFlow<UiEvent>()

    fun loadUsers() = viewModelScope.launch {
        users.value = repo.fetchUsers()
    }

    fun createUser(email: String, pass: String) = viewModelScope.launch {
        repo.addUser(email, pass)
        loadUsers()
    }

    // Mantener loadMovies para compatibilidad (lanza en background)
    fun loadMovies() = viewModelScope.launch {
        try {
            movies.value = repo.fetchMovies()
        } catch (e: Exception) {
            Log.w("ApiViewModel", "loadMovies: error al obtener películas", e)
        }
    }

    // Nueva función suspend para obtener películas y esperar a que termine
    suspend fun fetchMovies(): List<Movie> {
        val result = try {
            repo.fetchMovies()
        } catch (e: Exception) {
            Log.w("ApiViewModel", "fetchMovies: error al obtener películas", e)
            emptyList<Movie>()
        }
        movies.value = result
        Log.d("ApiViewModel", "fetchMovies: cargadas ${result.size} películas")
        return result
    }

    fun loadMovie(id: String) = viewModelScope.launch {
        try {
            Log.d("ApiViewModel", "loadMovie: solicitando id=$id")
            val movie = repo.fetchMovie(id)
            selectedMovie.value = movie
            Log.d("ApiViewModel", "loadMovie: recibido movie=${movie?.id}")
        } catch (e: Exception) {
            Log.w("ApiViewModel", "loadMovie: error al obtener detalle para id=$id", e)
            selectedMovie.value = null
        }
    }

    // Nuevo: función suspend para obtener un movie y actualizar selectedMovie (sin dispatch)
    suspend fun fetchMovie(id: String): Movie? {
        return try {
            Log.d("ApiViewModel", "fetchMovie(suspend): solicitando id=$id")
            val movie = repo.fetchMovie(id)
            selectedMovie.value = movie
            Log.d("ApiViewModel", "fetchMovie(suspend): recibido movie=${movie?.id}")
            movie
        } catch (e: Exception) {
            Log.w("ApiViewModel", "fetchMovie(suspend): error al obtener detalle para id=$id", e)
            selectedMovie.value = null
            null
        }
    }

    // Toggle favorite para una película: actualiza localmente y sincroniza con la API
    fun toggleFavorite(movieId: String) = viewModelScope.launch {
        val cur = currentUser.value ?: run {
            events.emit(UiEvent("Usuario no autenticado", true))
            return@launch
        }
        try {
            // Calcular nuevo valor
            val currentEntry = cur.movies.firstOrNull { it.movieId == movieId }
            val newFavorite = !(currentEntry?.favorite == true)
            // Construir usuario actualizado completo
            val updatedMoviesFull = cur.movies.map { um -> if (um.movieId == movieId) um.copy(favorite = newFavorite) else um }
            val updatedUserFull = cur.copy(movies = updatedMoviesFull)
            // Intentar enviar el usuario completo (contiene email/password y movies)
            val serverUser = try {
                repo.updateUser(updatedUserFull)
            } catch (e: Exception) {
                Log.w("ApiViewModel", "toggleFavorite: updateUser failed, falling back to updateUserMovies", e)
                null
            }
            if (serverUser == null) {
                // Si no pudo, enviar solo overrides
                val override = UserMovieOverride(movieId = movieId, favorite = newFavorite, watchlist = null)
                try {
                    val su = repo.updateUserMovies(cur.id, listOf(override))
                    // tratar como success
                    currentUser.value = su
                    userMovies.value = su.movies
                    val added = su.movies.firstOrNull { it.movieId == movieId }?.favorite == true
                    events.emit(UiEvent(if (added) "Añadido a favoritos" else "Quitado de favoritos", false))
                    loadUsers()
                    return@launch
                } catch (e: Exception) {
                    Log.w("ApiViewModel", "toggleFavorite: fallback updateUserMovies failed", e)
                    // continuar al manejo de failure
                }
            } else {
                currentUser.value = serverUser
                userMovies.value = serverUser.movies
                val added = serverUser.movies.firstOrNull { it.movieId == movieId }?.favorite == true
                events.emit(UiEvent(if (added) "Añadido a favoritos" else "Quitado de favoritos", false))
                loadUsers()
                return@launch
            }
            // Si llegamos aquí, la actualización falló
            val updatedMovies = cur.movies.map { um -> if (um.movieId == movieId) um.copy(favorite = newFavorite) else um }
            val updatedUser = cur.copy(movies = updatedMovies)
            currentUser.value = updatedUser
            userMovies.value = updatedUser.movies
            events.emit(UiEvent(if (newFavorite) "Favorito añadido (sincronización fallida)" else "Favorito eliminado (sincronización fallida)", true))
            loadUsers()
         } catch (e: Exception) {
             Log.w("ApiViewModel", "toggleFavorite: error", e)
             events.emit(UiEvent("Error al cambiar favorito", true))
         }
     }

     // Toggle watchlist para una película: actualiza localmente y sincroniza con la API
     fun toggleWatchlist(movieId: String) = viewModelScope.launch {
         val cur = currentUser.value ?: run {
             events.emit(UiEvent("Usuario no autenticado", true))
             return@launch
         }
         try {
             // Calcular nuevo valor y enviar solo override al servidor
             val currentEntry = cur.movies.firstOrNull { it.movieId == movieId }
             val newWatch = !(currentEntry?.watchlist == true)
             // Construir usuario actualizado completo
             val updatedMoviesFull = cur.movies.map { um -> if (um.movieId == movieId) um.copy(watchlist = newWatch) else um }
             val updatedUserFull = cur.copy(movies = updatedMoviesFull)
             // Intentar enviar el usuario completo primero
             val serverUser = try {
                 repo.updateUser(updatedUserFull)
             } catch (e: Exception) {
                 Log.w("ApiViewModel", "toggleWatchlist: updateUser failed, falling back to updateUserMovies", e)
                 null
             }
             if (serverUser == null) {
                 // fallback a overrides
                 val override = UserMovieOverride(movieId = movieId, favorite = null, watchlist = newWatch)
                 try {
                     val su = repo.updateUserMovies(cur.id, listOf(override))
                     currentUser.value = su
                     userMovies.value = su.movies
                     val added = su.movies.firstOrNull { it.movieId == movieId }?.watchlist == true
                     events.emit(UiEvent(if (added) "Añadido a watchlist" else "Quitado de watchlist", false))
                     loadUsers()
                     return@launch
                 } catch (e: Exception) {
                     Log.w("ApiViewModel", "toggleWatchlist: fallback updateUserMovies failed", e)
                 }
             } else {
                 currentUser.value = serverUser
                 userMovies.value = serverUser.movies
                 val added = serverUser.movies.firstOrNull { it.movieId == movieId }?.watchlist == true
                 events.emit(UiEvent(if (added) "Añadido a watchlist" else "Quitado de watchlist", false))
                 loadUsers()
                 return@launch
             }
             // Si falla todo, aplicar localmente
             val updatedMovies = cur.movies.map { um -> if (um.movieId == movieId) um.copy(watchlist = newWatch) else um }
             val updatedUser = cur.copy(movies = updatedMovies)
             currentUser.value = updatedUser
             userMovies.value = updatedUser.movies
             events.emit(UiEvent(if (newWatch) "Watchlist añadido (sincronización fallida)" else "Watchlist eliminado (sincronización fallida)", true))
             loadUsers()
         } catch (e: Exception) {
             Log.w("ApiViewModel", "toggleWatchlist: error", e)
             events.emit(UiEvent("Error al cambiar watchlist", true))
         }
     }

    // Método de prueba: enviar override simple al servidor y emitir el resultado como evento (debug)
    fun testUpdate(movieId: String) = viewModelScope.launch {
        val cur = currentUser.value ?: run {
           events.emit(UiEvent("Usuario no autenticado", true))
           return@launch
       }
       try {
            val override = UserMovieOverride(movieId = movieId, favorite = true, watchlist = false)
            val serverUser = repo.updateUserMovies(cur.id, listOf(override))
            events.emit(UiEvent("Server returned user id=${serverUser.id}", false))
           // actualizar estado local
           currentUser.value = serverUser
            userMovies.value = serverUser.movies
           loadUsers()
      } catch (e: Exception) {
         Log.w("ApiViewModel", "testUpdate: error", e)
           events.emit(UiEvent("Error al testear update: ${e.message}", true))
       }
    }

     // Autenticación: busca el email entre los usuarios remotos y comprueba la contraseña.
     // Si es correcto guarda currentUser y userMovies y devuelve true.
     suspend fun authenticate(email: String, password: String): Boolean {
         val all = repo.fetchUsers()
         // Guardar lista localmente también
         users.value = all
         val found = all.find { it.email.equals(email, ignoreCase = true) }
         val ok = if (found != null && (found.password == password)) {
             currentUser.value = found
             userMovies.value = found.movies
             true
         } else {
             false
         }
         Log.d("ApiViewModel", "authenticate: email=$email success=$ok userMovies=${userMovies.value.size}")
         return ok
     }

     // Registrar usuario creando una lista por defecto de UserMovieOverride a partir del catálogo
     suspend fun registerUser(email: String, password: String): Boolean {
         // Obtener catálogo
         val catalog = try {
             repo.fetchMovies()
         } catch (e: Exception) {
             Log.w("ApiViewModel", "registerUser: error al obtener catálogo", e)
             emptyList<Movie>()
         }
         // Mapear a UserMovieOverride con false por defecto
         val defaults = catalog.map { m -> UserMovieOverride(movieId = m.id, favorite = false, watchlist = false) }
         // Llamar API para crear usuario con la lista
         val created = try {
             repo.addUser(email, password, defaults)
         } catch (e: Exception) {
             Log.w("ApiViewModel", "registerUser: error al crear usuario", e)
             null
         }
         // Refrescar lista de usuarios
         val all = try {
             repo.fetchUsers()
         } catch (e: Exception) {
             Log.w("ApiViewModel", "registerUser: error al refrescar usuarios", e)
             emptyList<User>()
         }
         users.value = all
         // Si se creó, buscar por email y establecer currentUser
         val found = all.find { it.email.equals(email, ignoreCase = true) }
         val success = if (found != null) {
             currentUser.value = found
             userMovies.value = found.movies
             // También cargar catálogo global
             movies.value = catalog
             true
         } else {
             false
         }
         Log.d("ApiViewModel", "registerUser: email=$email success=$success userMovies=${userMovies.value.size}")
         return success
     }

    // Añadir logout: limpiar estado del usuario
    fun logout() = viewModelScope.launch {
        currentUser.value = null
        userMovies.value = emptyList()
        // refrescar lista de usuarios local/remote
        try {
            users.value = repo.fetchUsers()
        } catch (e: Exception) {
            // ignorar errores en logout
        }
    }
 }
