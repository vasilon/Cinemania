package com.cinemania.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cinemania.viewmodel.ApiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchListScreen(
    vm: ApiViewModel,
    onMovieClick: (String) -> Unit,
    onNavigateCatalog: () -> Unit,
    onNavigateFav: () -> Unit,
    onNavigateWatchlist: () -> Unit,
    onLogout: () -> Unit
) {
    val movies by vm.movies.collectAsState()
    val userMovies by vm.userMovies.collectAsState()

    // Obtener ids de watchlist
    val watchIds = userMovies.filter { it.watchlist }.map { it.movieId }.toSet()
    val watchMovies = movies.filter { watchIds.contains(it.id) }

    var selectedTab by remember { mutableStateOf("watchlist") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Usar Scaffold para asegurar que la NavigationBar siempre esté en la parte inferior
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Watchlist") },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == "catalog",
                    onClick = {
                        selectedTab = "catalog"
                        onNavigateCatalog()
                    },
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
    ) { innerPadding ->
        Surface(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Content
                if (watchMovies.isEmpty()) {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(text = "No tienes películas en la watchlist aún")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(watchMovies) { movie ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        vm.loadMovie(movie.id)
                                        onMovieClick(movie.id)
                                    },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        AsyncImage(
                                            model = movie.image,
                                            contentDescription = movie.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Bookmark,
                                            contentDescription = "Watchlist",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                        )
                                    }

                                    Text(text = movie.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(text = "Cerrar sesión") },
            text = { Text(text = "¿Estás seguro que quieres cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text(text = "Sí") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(text = "Cancelar") }
            }
        )
    }
}
