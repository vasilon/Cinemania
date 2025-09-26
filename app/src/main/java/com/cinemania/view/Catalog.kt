package com.cinemania.view

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgeDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.cinemania.data.model.Movie
import com.cinemania.viewmodel.ApiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    vm: ApiViewModel,
    modifier: Modifier = Modifier,
    onMovieClick: (String) -> Unit,
    onNavigateFav: () -> Unit,
    onNavigateWatchlist: () -> Unit,
    onLogout: () -> Unit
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
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Catálogo") },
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
                // Mostrar shimmer placeholders cuando aún no hay datos
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(4) {
                        ElevatedCard(modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)) {
                            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                                ShimmerItem(modifier = Modifier.padding(16.dp), height = 110.dp, width = 90.dp, corner = 8.dp)
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ShimmerItem(height = 20.dp, width = 200.dp)
                                    ShimmerItem(height = 16.dp, width = 120.dp)
                                    ShimmerItem(height = 12.dp, width = 80.dp)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayMovies) { movie: Movie ->
                        val userEntry = userMoviesState.firstOrNull { it.movieId == movie.id }
                        val isFav = userEntry?.favorite == true
                        val isWatch = userEntry?.watchlist == true

                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.loadMovie(movie.id)
                                    onMovieClick(movie.id)
                                },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    SubcomposeAsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(movie.image)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = movie.title,
                                        modifier = Modifier
                                            .size(110.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    ) {
                                        val state = painter.state
                                        if (state is AsyncImagePainter.State.Loading || state is AsyncImagePainter.State.Empty) {
                                            ShimmerItem(height = 110.dp, width = 90.dp, corner = 8.dp)
                                        } else if (state is AsyncImagePainter.State.Error) {
                                            Image(painter = painterResource(id = android.R.drawable.ic_menu_report_image), contentDescription = null, modifier = Modifier.size(110.dp))
                                        } else {
                                            SubcomposeAsyncImageContent()
                                        }
                                    }

                                    Column(modifier = Modifier
                                        .padding(start = 12.dp)
                                        .weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(text = movie.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(text = movie.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (isFav) {
                                                Badge(containerColor = MaterialTheme.colorScheme.primary) { Text(text = "Favorito", color = Color.White, fontSize = 12.sp) }
                                            }
                                            if (isWatch) {
                                                Badge(containerColor = MaterialTheme.colorScheme.secondary) { Text(text = "Watchlist", color = Color.White, fontSize = 12.sp) }
                                            }
                                        }
                                    }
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
