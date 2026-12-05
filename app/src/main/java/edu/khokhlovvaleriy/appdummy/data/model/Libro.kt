package edu.khokhlovvaleriy.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "libros",
    indices = [Index(value = ["titulo"])]   // acelera la búsqueda por título
)
data class Libro(

    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "titulo")
    val titulo: String,

    @ColumnInfo(name = "autor")
    val autor: String,

    @ColumnInfo(name = "year")
    val year: Int? = null,

    @ColumnInfo(name = "isbn")
    val isbn: String = "",

    @ColumnInfo(name = "cover")
    val cover: String? = null,

    @ColumnInfo(name = "es_favorito")
    val esFavorito: Boolean = false,

    @ColumnInfo(name = "leido")
    val leido: Boolean = false
)