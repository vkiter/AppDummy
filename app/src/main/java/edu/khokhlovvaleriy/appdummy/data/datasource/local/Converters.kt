package edu.khokhlovvaleriy.appdummy.data.datasource.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

class Converters {

    @TypeConverter
    fun listaAJson(valor: List<String>): String = Gson().toJson(valor)

    @TypeConverter
    fun jsonALista(valor: String): List<String> {
        val tipo = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(valor, tipo)
    }

    @TypeConverter
    fun fechaALong(fecha: Date?): Long? = fecha?.time

    @TypeConverter
    fun longAFecha(valor: Long?): Date? = valor?.let { Date(it) }
}