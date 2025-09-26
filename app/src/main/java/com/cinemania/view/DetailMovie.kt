package com.cinemania.view

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cinemania.viewmodel.ApiViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailMovieScreen(movieId: String, onBack: () -> Unit) {
    val vm: ApiViewModel = viewModel()
    val movieState by vm.selectedMovie.collectAsState()
    val movie = movieState
    val context = LocalContext.current

    val userMoviesState by vm.userMovies.collectAsState()

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Intentar cargar el detalle y esperar a que vm.selectedMovie se actualice
    LaunchedEffect(movieId) {
        isLoading = true
        errorMessage = null
        // Comprobar catálogo local primero para evitar retrasos
        val cached = vm.movies.value.firstOrNull { it.id == movieId }
        if (cached != null) {
            vm.selectedMovie.value = cached
            isLoading = false
            errorMessage = null
            return@LaunchedEffect
        }
        vm.loadMovie(movieId)
        // Esperar hasta 5s a que selectedMovie tenga el id correcto
        val success = withTimeoutOrNull(5000) {
            vm.selectedMovie.filter { it != null && it.id == movieId }.first()
            true
        } ?: false
        if (!success) {
            errorMessage = "No se pudo cargar el detalle. Intenta de nuevo."
            isLoading = false
        } else {
            isLoading = false
            errorMessage = null
        }
    }

    // Estado derivado: si la película está marcada como favorita/watchlist por el usuario
    val userEntry = userMoviesState.firstOrNull { it.movieId == movieId }
    val isFav = userEntry?.favorite == true
    val isWatch = userEntry?.watchlist == true

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar simple compatible con todas las versiones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text(
                    text = movie?.title ?: "Detalle",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (isLoading) {
                Box(modifier = Modifier
                    .fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Text(text = "Cargando detalle...")
                    }
                }
                return@Column
            }

            if (errorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = errorMessage ?: "Error desconocido")
                        Button(onClick = {
                            // reintentar
                            isLoading = true
                            errorMessage = null
                            vm.loadMovie(movieId)
                        }, modifier = Modifier.padding(top = 12.dp)) {
                            Text(text = "Reintentar")
                        }
                    }
                }
                return@Column
            }

            if (movie == null) {
                // Caso extremo: no hay movie pero tampoco error (mostrar mensaje)
                Box(modifier = Modifier
                    .fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Detalle no disponible")
                }
                return@Column
            }

            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        AsyncImage(
                            model = movie.image,
                            contentDescription = movie.title,
                            placeholder = painterResource(id = android.R.drawable.ic_menu_gallery),
                            error = painterResource(id = android.R.drawable.ic_menu_report_image),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                        )
                    }
                }

                Text(text = movie.title, style = MaterialTheme.typography.headlineSmall)
                Text(text = "ID: ${movie.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = movie.description, style = MaterialTheme.typography.bodyMedium)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        // Abrir trailer en navegador con manejo de errores
                        try {
                            if (movie.trailer.isNullOrEmpty()) throw ActivityNotFoundException()
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(movie.trailer))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            errorMessage = "No se pudo abrir el trailer"
                        }
                    }) {
                        Text(text = "Ver trailer")
                    }

                    // Acciones: Favorito / Watchlist conectadas al ViewModel
                    Row {
                        Button(onClick = { vm.toggleFavorite(movieId) }, modifier = Modifier.padding(end = 8.dp)) {
                            Text(text = if (isFav) "Quitar favorito" else "Añadir favorito")
                        }
                        Button(onClick = { vm.toggleWatchlist(movieId) }) {
                            Text(text = if (isWatch) "Quitar watchlist" else "Añadir watchlist")
                        }
                    }
                }

                // Botón de debug: forzar un PUT de prueba y mostrar resultado via snackbar/eventos
                androidx.compose.material3.TextButton(onClick = { vm.testUpdate(movieId) }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(text = "DEBUG: probar update")
                }

            }
        }
    }
}