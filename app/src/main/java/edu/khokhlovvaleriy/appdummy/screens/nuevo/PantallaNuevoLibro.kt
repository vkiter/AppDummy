package edu.khokhlovvaleriy.appdummy.screens.nuevo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.khokhlovvaleriy.appdummy.screens.CaratulaLibro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaNuevoLibro(
    onGuardado: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NuevoLibroViewModel = viewModel(factory = NuevoLibroViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.guardado) {
        if (uiState.guardado) onGuardado()
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Añadir libro") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.titulo,
                    onValueChange = viewModel::actualizarTitulo,
                    label = { Text("Título *") },
                    supportingText = { Text("A partir de 3 letras se buscan sugerencias") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.buscando) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            items(uiState.sugerencias, key = { it.id }) { libro ->
                ListItem(
                    headlineContent = { Text(libro.titulo) },
                    supportingContent = { Text("${libro.autor} • ${libro.year ?: "s. f."}") },
                    leadingContent = {
                        CaratulaLibro(
                            coverUrl = libro.cover,
                            titulo = libro.titulo,
                            modifier = Modifier.width(40.dp)
                        )
                    },
                    modifier = Modifier.clickable { viewModel.seleccionarSugerencia(libro) }
                )
                HorizontalDivider()
            }

            item {
                OutlinedTextField(
                    value = uiState.isbn,
                    onValueChange = viewModel::actualizarIsbn,
                    label = { Text("ISBN-13") },
                    isError = !uiState.isbnValido,
                    supportingText = {
                        Text(
                            if (uiState.isbnValido) "Opcional. Pulsa la lupa para buscar por ISBN"
                            else "ISBN-13 no válido (revisa los 13 dígitos)"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = {
                        IconButton(onClick = viewModel::buscarPorIsbn) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar por ISBN")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.autor,
                    onValueChange = viewModel::actualizarAutor,
                    label = { Text("Autor *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = uiState.year,
                        onValueChange = viewModel::actualizarYear,
                        label = { Text("Año") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    CaratulaLibro(
                        coverUrl = uiState.cover,
                        titulo = uiState.titulo,
                        modifier = Modifier.width(90.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = viewModel::guardar,
                    enabled = uiState.puedeGuardar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar en la biblioteca")
                }
            }
        }
    }
}