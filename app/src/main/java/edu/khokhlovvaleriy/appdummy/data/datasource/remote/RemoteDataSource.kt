package edu.khokhlovvaleriy.appdummy.data.datasource.remote

import edu.khokhlovvaleriy.appdummy.data.datasource.remote.dto.toLibro
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.dto.toLibros
import edu.khokhlovvaleriy.appdummy.data.model.Libro

class RemoteDataSource(private val apiService: OpenLibraryApiService) {

    suspend fun buscarPorTitulo(titulo: String): List<Libro> =
        apiService.buscarPorTitulo(titulo = titulo)
            .docs
            .orEmpty()
            .toLibros()

    suspend fun buscarPorIsbn(isbn: String): Libro? =
        apiService.buscarPorIsbn(consulta = "isbn:$isbn")
            .docs
            ?.firstOrNull()
            ?.toLibro(isbnBuscado = isbn)
}