package edu.khokhlovvaleriy.appdummy.data.datasource.remote

import edu.khokhlovvaleriy.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {

    @GET("search.json")
    suspend fun buscarPorTitulo(
        @Query("title") titulo: String,
        @Query("fields") campos: String = OpenLibrary.CAMPOS,
        @Query("limit") limite: Int = 10
    ): BusquedaResponseDto

    @GET("search.json")
    suspend fun buscarPorIsbn(
        @Query("q") consulta: String,
        @Query("fields") campos: String = OpenLibrary.CAMPOS,
        @Query("limit") limite: Int = 1
    ): BusquedaResponseDto
}