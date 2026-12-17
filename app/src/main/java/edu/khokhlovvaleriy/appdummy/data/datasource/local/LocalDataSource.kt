package edu.khokhlovvaleriy.appdummy.data.datasource.local

import edu.khokhlovvaleriy.appdummy.data.model.ConteoGrupo
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val dao: LibrosDao) {

    fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()
    fun observarPorTitulo(texto: String): Flow<List<Libro>> = dao.observarPorTitulo(texto)
    fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)
    fun observarAutores(): Flow<List<String>> = dao.observarAutores()

    fun contarLibros(): Flow<Int> = dao.contarLibros()
    fun contarPorDecada(): Flow<List<ConteoGrupo>> = dao.contarPorDecada()
    fun contarPorEstado(): Flow<List<ConteoGrupo>> = dao.contarPorEstado()

    suspend fun insertarIgnorando(libros: List<Libro>) = dao.insertarIgnorando(libros)
    suspend fun upsertConservandoFavorito(libros: List<Libro>) =
        dao.upsertConservandoFavorito(libros)
    suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = dao.toggleLeido(id)

    suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro> =
        dao.obtenerCaducados(anteriorA, maximo)

    fun observarUltimaSincronizacion(): Flow<Long?> = dao.observarUltimaSincronizacion()

    suspend fun marcarComprobado(id: String, instante: Long) =
        dao.marcarComprobado(id, instante)

    suspend fun refrescarDesdeRed(id: String, datos: Libro, instante: Long) =
        dao.refrescarDesdeRed(
            id = id,
            titulo = datos.titulo,
            autor = datos.autor,
            year = datos.year,
            isbn = datos.isbn,
            cover = datos.cover,
            instante = instante
        )
}