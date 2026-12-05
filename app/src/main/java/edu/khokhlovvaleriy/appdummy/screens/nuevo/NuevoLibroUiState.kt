package edu.khokhlovvaleriy.appdummy.screens.nuevo

import edu.khokhlovvaleriy.appdummy.data.model.Libro
import edu.khokhlovvaleriy.appdummy.utils.Isbn

data class NuevoLibroUiState(
    val titulo: String = "",
    val autor: String = "",
    val year: String = "",
    val isbn: String = "",
    val cover: String? = null,
    val idOpenLibrary: String? = null,
    val sugerencias: List<Libro> = emptyList(),
    val buscando: Boolean = false,
    val mensaje: String? = null,
    val guardado: Boolean = false
) {
    val isbnValido: Boolean
        get() = isbn.isEmpty() || Isbn.esValido13(isbn)

    val puedeGuardar: Boolean
        get() = titulo.isNotBlank() && autor.isNotBlank() && isbnValido && !buscando
}