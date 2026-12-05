package edu.khokhlovvaleriy.appdummy.data.datasource.local

import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

// ─── data/datasource/local/LocalDataSource.kt ───
// Única clase que conoce el DAO: el resto de la app pasa por aquí.
class LocalDataSource(private val dao: LibrosDao) {

    // ─── Lecturas reactivas ───
    fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()
    fun observarPorTitulo(texto: String): Flow<List<Libro>> = dao.observarPorTitulo(texto)
    fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)
    fun observarAutores(): Flow<List<String>> = dao.observarAutores()

    // ─── Escrituras ───
    suspend fun insertarIgnorando(libros: List<Libro>) = dao.insertarIgnorando(libros)
    suspend fun upsertConservandoFavorito(libros: List<Libro>) =
        dao.upsertConservandoFavorito(libros)
    suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = dao.toggleLeido(id)
}