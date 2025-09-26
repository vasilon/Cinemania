package com.cinemania.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cinemania.data.model.Movie
import com.cinemania.viewmodel.ApiViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.CircularProgressIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    vm: ApiViewModel,
    modifier: Modifier = Modifier,
    onMovieClick: (String) -> Unit,
    onNavigateFav: () -> Unit,
    onNavigateWatchlist: () -> Unit
) {
    val moviesState by vm.movies.collectAsState()
    val userMoviesState by vm.userMovies.collectAsState()

    // Mostrar siempre el catálogo completo en Catalog
    val displayMovies = moviesState

    // Si el catálogo aún no se ha cargado, forzar la carga
    LaunchedEffect(Unit) {
        if (moviesState.isEmpty()) vm.fetchMovies()
    }

    var selectedTab by remember { mutableStateOf("catalog") }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == "catalog",
                    onClick = { selectedTab = "catalog" },
                    icon = { Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = "Catálogo") },
                    label = { Text("Catálogo") }
                )
                NavigationBarItem(
                    selected = selectedTab == "fav",
                    onClick = {
                        selectedTab = "fav"
                        onNavigateFav()
                    },
                    icon = { Icon(imageVector = Icons.Default.Favorite, contentDescription = "Favoritos") },
                    label = { Text("Favoritos") }
                )
                NavigationBarItem(
                    selected = selectedTab == "watchlist",
                    onClick = {
                        selectedTab = "watchlist"
                        onNavigateWatchlist()
                    },
                    icon = { Icon(imageVector = Icons.Default.Bookmark, contentDescription = "Watchlist") },
                    label = { Text("Watchlist") }
                )
            }
        }
    ) { inner ->
        Surface(modifier = Modifier
            .fillMaxSize()
            .padding(inner)) {

            if (displayMovies.isEmpty()) {
                // si no hay películas para mostrar pero el catálogo aún no cargó, mostrar loader
                if (moviesState.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Text(text = "Cargando películas...")
                    }
                } else {
                    // catálogo cargado pero no hay coincidencias
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "No hay películas")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(displayMovies) { movie: Movie ->
                        // comprobar estado del usuario para esta película
                        val userEntry = userMoviesState.firstOrNull { it.movieId == movie.id }
                        val isFav = userEntry?.favorite == true
                        val isWatch = userEntry?.watchlist == true

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.loadMovie(movie.id)
                                    onMovieClick(movie.id)
                                },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    AsyncImage(
                                        model = movie.image,
                                        contentDescription = movie.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                    )
                                    // Icons overlay top-right
                                    Row(modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)) {
                                        IconButton(onClick = { vm.toggleFavorite(movie.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Favorito",
                                                tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                        IconButton(onClick = { vm.toggleWatchlist(movie.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Bookmark,
                                                contentDescription = "Watchlist",
                                                tint = if (isWatch) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = movie.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Preview omitted
