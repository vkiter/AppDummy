package edu.khokhlovvaleriy.appdummy.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Book
import androidx.compose.ui.graphics.vector.ImageVector

data class ItemNavegacion(
    val etiqueta: String,
    val ruta: Any,
    val icono: ImageVector,
    val iconoSeleccionado: ImageVector = icono
)

val itemsNavegacionPrincipal = listOf(
    ItemNavegacion(
        etiqueta = "Catálogo",
        ruta = Listado,
        icono = Icons.Outlined.Book,
        iconoSeleccionado = Icons.Filled.Book
    ),
    ItemNavegacion(
        etiqueta = "Favoritos",
        ruta = Favoritos,
        icono = Icons.Filled.FavoriteBorder,
        iconoSeleccionado = Icons.Filled.Favorite
    ),
    ItemNavegacion(
        etiqueta = "Estadísticas",
        ruta = Estadisticas,
        icono = Icons.Outlined.BarChart,
        iconoSeleccionado = Icons.Filled.BarChart
    )
)