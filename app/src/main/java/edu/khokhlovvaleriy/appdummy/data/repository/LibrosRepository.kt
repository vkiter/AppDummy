package edu.khokhlovvaleriy.appdummy.data.repository

import edu.khokhlovvaleriy.appdummy.data.datasource.local.LocalDataSource
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

// ─── data/repository/LibrosRepository.kt ───
// Room es la única fuente de verdad: la UI siempre lee de Room.
class LibrosRepository(
    private val localDataSource: LocalDataSource
) {

    // ─── Lectura local (la UI siempre observa Room) ───
    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()
    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(texto)
    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)
    fun observarAutores(): Flow<List<String>> = localDataSource.observarAutores()

    // ─── Escritura local ───
    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)

    // Si el libro ya estaba guardado, conserva su favorito y su leído
    suspend fun guardarLibro(libro: Libro) =
        localDataSource.upsertConservandoFavorito(listOf(libro))

    // Carga los libros de ejemplo la primera vez (los que ya existen se ignoran)
    suspend fun insertarEjemplos() {
        localDataSource.insertarIgnorando(librosEjemplo)
    }

    companion object {
        // Libros de ejemplo que se cargan la primera vez
        private val librosEjemplo = listOf(
            Libro(
                id = "ejemplo-1",
                titulo = "Proyecto Hail Mary",
                autor = "Andy Weir",
                year = 2021,
                isbn = "9788418037016",
                cover = "https://covers.openlibrary.org/b/isbn/9788418037016-L.jpg?default=false",
                esFavorito = true
            ),
            Libro(
                id = "ejemplo-2",
                titulo = "Juego de tronos",
                autor = "George R.R. Martin",
                year = 1996,
                isbn = "9780307951182",
                cover = "https://covers.openlibrary.org/b/isbn/9780307951182-L.jpg?default=false",
                esFavorito = true,
                leido = true
            ),
            Libro(
                id = "ejemplo-3",
                titulo = "Festín de cuervos",
                autor = "George R.R. Martin",
                year = 2005,
                isbn = "9780307951212",
                cover = "https://covers.openlibrary.org/b/isbn/9780307951212-L.jpg?default=false"
            ),
            Libro(
                id = "ejemplo-4",
                titulo = "Cementerio de animales",
                autor = "Stephen King",
                year = 1983,
                isbn = "9788401499845",
                cover = "https://covers.openlibrary.org/b/isbn/9788401499845-L.jpg?default=false",
                leido = true
            ),
            Libro(
                id = "ejemplo-5",
                titulo = "El juego de Ender",
                autor = "Orson Scott Card",
                year = 1985,
                isbn = "9788498720068",
                cover = "https://covers.openlibrary.org/b/isbn/9788498720068-L.jpg?default=false",
                leido = true
            )
        )
    }
}