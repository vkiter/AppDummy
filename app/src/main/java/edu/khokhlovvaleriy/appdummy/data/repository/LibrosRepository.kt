package edu.khokhlovvaleriy.appdummy.data.repository

import edu.khokhlovvaleriy.appdummy.data.datasource.local.LocalDataSource
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.RemoteDataSource
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()
    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(texto)
    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)
    fun observarAutores(): Flow<List<String>> = localDataSource.observarAutores()

    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)

    suspend fun guardarLibro(libro: Libro) =
        localDataSource.upsertConservandoFavorito(listOf(libro))

    suspend fun insertarEjemplos() {
        localDataSource.insertarIgnorando(librosEjemplo)
    }

    suspend fun buscarEnApiPorTitulo(titulo: String): Result<List<Libro>> =
        ejecutarPeticion { remoteDataSource.buscarPorTitulo(titulo) }

    suspend fun buscarEnApiPorIsbn(isbn: String): Result<Libro?> =
        ejecutarPeticion { remoteDataSource.buscarPorIsbn(isbn) }

    private suspend fun <T> ejecutarPeticion(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión a internet. Comprueba la red."))
        } catch (e: HttpException) {
            Result.failure(Exception(mensajeDeError(e.code())))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Error inesperado: ${e.message}"))
        }

    private fun mensajeDeError(codigo: Int): String = when (codigo) {
        403 -> "Acceso denegado por Open Library (403)."
        404 -> "No se ha encontrado en Open Library (404)."
        429 -> "Demasiadas peticiones. Espera unos segundos (429)."
        in 500..599 -> "Error del servidor de Open Library ($codigo)."
        else -> "Error HTTP $codigo"
    }

    companion object {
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