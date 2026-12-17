package edu.khokhlovvaleriy.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import edu.khokhlovvaleriy.appdummy.data.model.ConteoGrupo
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

@Dao
interface LibrosDao {

    @Query("SELECT * FROM libros ORDER BY titulo ASC")
    fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo ASC")
    fun observarFavoritos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE titulo LIKE '%' || :texto || '%' ORDER BY titulo ASC")
    fun observarPorTitulo(texto: String): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    fun observarPorId(id: String): Flow<Libro?>

    @Query("SELECT DISTINCT autor FROM libros ORDER BY autor ASC")
    fun observarAutores(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIgnorando(libros: List<Libro>): List<Long>

    @Query("UPDATE libros SET es_favorito = NOT es_favorito WHERE id = :id")
    suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    suspend fun toggleLeido(id: String)

    @Query(
        """
        UPDATE libros SET titulo = :titulo, autor = :autor, year = :year,
            isbn = :isbn, cover = :cover
        WHERE id = :id
        """
    )
    suspend fun actualizarDesdeRed(
        id: String,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String?
    )

    @Transaction
    suspend fun upsertConservandoFavorito(libros: List<Libro>) {
        val resultados = insertarIgnorando(libros)
        libros.forEachIndexed { indice, libro ->
            if (resultados[indice] == -1L) {
                actualizarDesdeRed(
                    id = libro.id,
                    titulo = libro.titulo,
                    autor = libro.autor,
                    year = libro.year,
                    isbn = libro.isbn,
                    cover = libro.cover
                )
            }
        }
    }

    @Query(
        """
        SELECT * FROM libros
        WHERE isbn <> '' AND actualizado_en < :anteriorA
        ORDER BY actualizado_en ASC
        LIMIT :maximo
        """
    )
    suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro>

    @Query("SELECT MAX(actualizado_en) FROM libros")
    fun observarUltimaSincronizacion(): Flow<Long?>

    @Query("UPDATE libros SET actualizado_en = :instante WHERE id = :id")
    suspend fun marcarComprobado(id: String, instante: Long)

    @Query(
        """
        UPDATE libros SET titulo = :titulo, autor = :autor, year = :year,
            isbn = :isbn, cover = :cover, actualizado_en = :instante
        WHERE id = :id
        """
    )
    suspend fun refrescarDesdeRed(
        id: String,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String?,
        instante: Long
    )

    @Query("SELECT COUNT(*) FROM libros")
    fun contarLibros(): Flow<Int>

    @Query(
        """
        SELECT ((year / 10) * 10) || 's' AS etiqueta, COUNT(*) AS total
        FROM libros
        WHERE year IS NOT NULL
        GROUP BY year / 10
        ORDER BY year / 10 ASC
        """
    )
    fun contarPorDecada(): Flow<List<ConteoGrupo>>

    @Query(
        """
        SELECT 'Leídos' AS etiqueta, COUNT(*) AS total FROM libros WHERE leido = 1
        UNION ALL
        SELECT 'Pendientes' AS etiqueta, COUNT(*) AS total FROM libros WHERE leido = 0
        UNION ALL
        SELECT 'Favoritos' AS etiqueta, COUNT(*) AS total FROM libros WHERE es_favorito = 1
        """
    )
    fun contarPorEstado(): Flow<List<ConteoGrupo>>
}