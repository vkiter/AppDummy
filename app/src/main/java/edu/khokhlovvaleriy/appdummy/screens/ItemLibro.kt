package edu.khokhlovvaleriy.appdummy.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import edu.khokhlovvaleriy.appdummy.ui.theme.AppDummyTheme

@Composable
fun ItemLibro(
    libro: Libro,
    onClick: () -> Unit,
    onToggleLeido: () -> Unit,
    onToggleFavorito: () -> Unit,
    onCompartir: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(libro.titulo, style = MaterialTheme.typography.titleSmall, maxLines = 2)

            Spacer(modifier = Modifier.height(4.dp))
            CaratulaLibro(
                coverUrl = libro.cover,
                titulo = libro.titulo,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${libro.autor} • ${libro.year ?: "s. f."}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(modifier = Modifier.weight(1f), onClick = onToggleLeido) {
                    Icon(
                        imageVector = if (libro.leido) Icons.Default.BookmarkAdded
                        else Icons.Default.BookmarkBorder,
                        contentDescription = if (libro.leido) "Quitar leído" else "Marcar como leído",
                        tint = if (libro.leido) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(modifier = Modifier.weight(1f), onClick = onToggleFavorito) {
                    Icon(
                        imageVector = if (libro.esFavorito) Icons.Default.Favorite
                        else Icons.Default.FavoriteBorder,
                        contentDescription = if (libro.esFavorito) "Quitar favorito" else "Añadir favorito",
                        tint = if (libro.esFavorito) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(modifier = Modifier.weight(1f), onClick = onCompartir) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Compartir",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

fun compartirLibro(context: Context, libro: Libro) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Te recomiendo '${libro.titulo}' de ${libro.autor}")
    }
    context.startActivity(Intent.createChooser(intent, "Compartir con..."))
}

@Preview(showBackground = true)
@Composable
fun ItemLibroPreview() {
    AppDummyTheme {
        ItemLibro(
            libro = Libro(id = "1", titulo = "Proyecto Hail Mary", autor = "Andy Weir", year = 2021),
            onClick = { },
            onToggleLeido = { },
            onToggleFavorito = { },
            onCompartir = { }
        )
    }
}