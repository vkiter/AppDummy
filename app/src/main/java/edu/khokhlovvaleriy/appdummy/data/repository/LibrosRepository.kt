package edu.khokhlovvaleriy.appdummy.data.repository

import edu.khokhlovvaleriy.appdummy.data.datasource.local.LocalDataSource
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.RemoteDataSource
import edu.khokhlovvaleriy.appdummy.data.model.ConteoGrupo
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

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
    fun observarUltimaSincronizacion(): Flow<Long?> =
        localDataSource.observarUltimaSincronizacion()

    fun observarTotalLibros(): Flow<Int> = localDataSource.contarLibros()
    fun observarConteoPorDecada(): Flow<List<ConteoGrupo>> = localDataSource.contarPorDecada()
    fun observarConteoPorEstado(): Flow<List<ConteoGrupo>> = localDataSource.contarPorEstado()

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

    suspend fun sincronizarBiblioteca(forzar: Boolean = false): ResultadoSincronizacion {
        val ahora = System.currentTimeMillis()
        val limite = if (forzar) ahora + 1 else ahora - PERIODO_VALIDEZ.inWholeMilliseconds

        val pendientes = localDataSource.obtenerCaducados(limite, MAXIMO_POR_SINCRONIZACION)
        if (pendientes.isEmpty()) return ResultadoSincronizacion()

        var actualizados = 0
        var sinCambios = 0

        for ((indice, libro) in pendientes.withIndex()) {
            if (indice > 0) delay(PAUSA_ENTRE_PETICIONES)

            val remoto = ejecutarPeticion { remoteDataSource.buscarPorIsbn(libro.isbn) }
                .getOrElse { error ->
                    return ResultadoSincronizacion(actualizados, sinCambios, error.message)
                }

            val instante = System.currentTimeMillis()
            if (remoto == null) {
                localDataSource.marcarComprobado(libro.id, instante)
                sinCambios++
            } else {
                localDataSource.refrescarDesdeRed(
                    id = libro.id,
                    datos = remoto.copy(isbn = remoto.isbn.ifBlank { libro.isbn }),
                    instante = instante
                )
                actualizados++
            }
        }
        return ResultadoSincronizacion(actualizados, sinCambios)
    }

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
        private val PERIODO_VALIDEZ = 7.days

        private const val MAXIMO_POR_SINCRONIZACION = 20

        private val PAUSA_ENTRE_PETICIONES = 1_100.milliseconds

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