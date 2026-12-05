package edu.khokhlovvaleriy.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

// ─── data/datasource/local/LibrosDao.kt ───
@Dao
interface LibrosDao {

    // ─── Lecturas reactivas: devuelven Flow y NO llevan suspend ───
    // Room vuelve a emitir la lista cada vez que cambia la tabla.

    @Query("SELECT * FROM libros ORDER BY titulo ASC")
    fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo ASC")
    fun observarFavoritos(): Flow<List<Libro>>

    // Búsqueda resuelta en SQL (Tema 6)
    @Query("SELECT * FROM libros WHERE titulo LIKE '%' || :texto || '%' ORDER BY titulo ASC")
    fun observarPorTitulo(texto: String): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    fun observarPorId(id: String): Flow<Libro?>

    @Query("SELECT DISTINCT autor FROM libros ORDER BY autor ASC")
    fun observarAutores(): Flow<List<String>>

    // ─── Escrituras: siempre suspend ───

    // IGNORE: si el id ya existe, no hace nada y devuelve -1 para esa fila
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIgnorando(libros: List<Libro>): List<Long>

    @Query("UPDATE libros SET es_favorito = NOT es_favorito WHERE id = :id")
    suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    suspend fun toggleLeido(id: String)

    // Actualiza solo los datos que vienen de la API: NO toca es_favorito ni leido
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

    // Inserta los libros nuevos y, en los que ya existen, actualiza sus datos
    // conservando la marca de favorito y de leído del usuario.
    // @Transaction: todo se hace de golpe o no se hace nada.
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
}