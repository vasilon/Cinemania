package com.cinemania.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cinemania.view.LoginScreen
import com.cinemania.view.RegisterScreen
import com.cinemania.view.CatalogScreen
import com.cinemania.view.DetailMovieScreen
import com.cinemania.view.FavListScreen
import com.cinemania.view.WatchListScreen
import com.cinemania.viewmodel.ApiViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch


object Routes {
    const val Login = "login"
    const val Register = "register"
    const val Catalog = "catalog"
    const val Detail = "detail"
    const val WatchList = "watchlist"
    const val FavList = "favlist"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.Login
) {

    val vm: ApiViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Collect events and show snackbars
    LaunchedEffect(vm) {
        vm.events.collect { ev ->
            scope.launch {
                snackbarHostState.showSnackbar(ev.message)
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        NavHost(navController = navController, startDestination = startDestination, modifier = Modifier.padding(paddingValues)) {
            composable(Routes.Login) {
                val isLoadingState = remember { mutableStateOf(false) }
                val errorState = remember { mutableStateOf<String?>(null) }

                LoginScreen(
                    onLogin = { email, pass ->
                        // ejecutar autenticación y navegar en caso de éxito
                        scope.launch {
                            isLoadingState.value = true
                            errorState.value = null
                            try {
                                val ok = vm.authenticate(email, pass)
                                if (ok) {
                                    // Cargar catálogo global de forma síncrona antes de navegar
                                    vm.fetchMovies()
                                    // userMovies ya se cargaron dentro de authenticate
                                    navController.navigate(Routes.Catalog) {
                                        popUpTo(Routes.Login) { inclusive = true }
                                    }
                                } else {
                                    errorState.value = "Email o contraseña incorrectos"
                                }
                            } catch (e: Exception) {
                                errorState.value = "Error de red o servidor"
                            } finally {
                                isLoadingState.value = false
                            }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate(Routes.Register)
                    },
                    errorMessage = errorState.value,
                    isLoading = isLoadingState.value
                )
            }

            composable(Routes.Register) {
                val isLoadingState = remember { mutableStateOf(false) }
                val errorState = remember { mutableStateOf<String?>(null) }

                RegisterScreen(
                    onRegister = { email, pass ->
                        scope.launch {
                            isLoadingState.value = true
                            errorState.value = null
                            try {
                                val ok = vm.registerUser(email, pass)
                                if (ok) {
                                    navController.navigate(Routes.Catalog) {
                                        popUpTo(Routes.Login) { inclusive = true }
                                    }
                                } else {
                                    errorState.value = "No se pudo crear el usuario"
                                }
                            } catch (e: Exception) {
                                errorState.value = "Error de red o servidor"
                            } finally {
                                isLoadingState.value = false
                            }
                        }
                    },
                    onBack = { navController.popBackStack() },
                    errorMessage = errorState.value,
                    isLoading = isLoadingState.value
                )
            }

            composable(Routes.Catalog) {
                CatalogScreen(
                    vm = vm,
                    onMovieClick = { movieId ->
                        // cargar detalles y navegar usando la instancia vm del scope
                        vm.loadMovie(movieId)
                        navController.navigate("${Routes.Detail}/$movieId")
                    },
                    onNavigateFav = {
                        navController.navigate(Routes.FavList)
                    },
                    onNavigateWatchlist = {
                        navController.navigate(Routes.WatchList)
                    },
                    onLogout = {
                        // limpiar estado y navegar a login
                        vm.logout()
                        navController.navigate(Routes.Login) {
                            popUpTo(Routes.Login) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = "${Routes.Detail}/{movieId}") { backStackEntry ->
                val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
                // Usar la pantalla de detalle real que consume vm.selectedMovie
                DetailMovieScreen(movieId = movieId, onBack = { navController.popBackStack() })
            }

            composable(Routes.WatchList) {
                 // Usar la pantalla real de WatchList que consume el mismo ViewModel
                 WatchListScreen(
                     vm = vm,
                     onMovieClick = { movieId ->
                         vm.loadMovie(movieId)
                         navController.navigate("${Routes.Detail}/$movieId")
                     },
                     onNavigateCatalog = { navController.navigate(Routes.Catalog) },
                     onNavigateFav = { navController.navigate(Routes.FavList) },
                     onNavigateWatchlist = { /* ya estamos en watchlist */ },
                     onLogout = {
                        vm.logout()
                        navController.navigate(Routes.Login) {
                            popUpTo(Routes.Login) { inclusive = true }
                        }
                    }
                 )
             }

             composable(Routes.FavList) {
                 // pasar vm para que FavListScreen use el mismo estado
                 FavListScreen(
                     vm = vm,
                     onMovieClick = { movieId ->
                         vm.loadMovie(movieId)
                         navController.navigate("${Routes.Detail}/$movieId")
                     },
                     onNavigateCatalog = { navController.navigate(Routes.Catalog) },
                     onNavigateFav = { /* ya estamos en favlist */ },
                     onNavigateWatchlist = { navController.navigate(Routes.WatchList) },
                     onLogout = {
                        vm.logout()
                        navController.navigate(Routes.Login) {
                            popUpTo(Routes.Login) { inclusive = true }
                        }
                    }
                 )
             }
        }
    }
}
