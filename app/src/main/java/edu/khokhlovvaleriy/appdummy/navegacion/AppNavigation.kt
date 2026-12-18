package edu.khokhlovvaleriy.appdummy.navegacion

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.khokhlovvaleriy.appdummy.screens.PantallaBienvenida
import edu.khokhlovvaleriy.appdummy.screens.PantallaGestionPermisos
import edu.khokhlovvaleriy.appdummy.screens.detalle.PantallaDetalle
import edu.khokhlovvaleriy.appdummy.screens.estadisticas.PantallaEstadisticas
import edu.khokhlovvaleriy.appdummy.screens.favoritos.PantallaFavoritos
import edu.khokhlovvaleriy.appdummy.screens.listado.PantallaListado
import edu.khokhlovvaleriy.appdummy.screens.nuevo.PantallaNuevoLibro

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination

    val mostrarBarra = itemsNavegacionPrincipal.any { item ->
        destinoActual?.hierarchy?.any { it.hasRoute(item.ruta::class) } == true
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                AppDummyBottomBar(
                    destinoActual = destinoActual,
                    onSeleccionar = { ruta ->
                        navController.navigate(ruta) {
                            popUpTo<Listado> { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Inicio,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable<Inicio> {
                PantallaBienvenida(
                    onEntrar = {
                        navController.navigate(Listado) {
                            popUpTo<Inicio> { inclusive = true }
                        }
                    }
                )
            }

            composable<Listado> {
                PantallaListado(
                    onNavegaADetalle = { id -> navController.navigate(Detalle(id = id)) },
                    onAbrirPermisos = { navController.navigate(Permisos) },
                    onNavegaANuevoLibro = { navController.navigate(NuevoLibro) }
                )
            }

            composable<Detalle> {
                PantallaDetalle(onVolver = { navController.navigateUp() })
            }

            composable<Favoritos> {
                PantallaFavoritos(
                    onNavegaADetalle = { id -> navController.navigate(Detalle(id = id)) }
                )
            }

            composable<Estadisticas> {
                PantallaEstadisticas()
            }

            composable<Permisos> {
                PantallaGestionPermisos(onVolver = { navController.navigateUp() })
            }

            composable<NuevoLibro> {
                PantallaNuevoLibro(
                    onGuardado = { navController.navigateUp() },
                    onCancelar = { navController.navigateUp() }
                )
            }
        }
    }
}