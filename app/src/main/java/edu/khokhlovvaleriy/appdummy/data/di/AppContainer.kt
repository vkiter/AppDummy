package edu.khokhlovvaleriy.appdummy.data.di

import android.content.Context
import edu.khokhlovvaleriy.appdummy.data.datasource.local.AppDatabase
import edu.khokhlovvaleriy.appdummy.data.datasource.local.LocalDataSource
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.RemoteDataSource
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.RetrofitClient
import edu.khokhlovvaleriy.appdummy.data.repository.LibrosRepository
import edu.khokhlovvaleriy.appdummy.utils.ObservadorConectividad
import okhttp3.OkHttpClient

interface AppContainer {
    val librosRepository: LibrosRepository
    val okHttpClient: OkHttpClient
    val observadorConectividad: ObservadorConectividad
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database by lazy { AppDatabase.getDatabase(context) }
    private val localDataSource by lazy { LocalDataSource(database.libroDao()) }

    override val okHttpClient: OkHttpClient by lazy { RetrofitClient.okHttpClient }
    private val remoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.openLibraryApiService)
    }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource, remoteDataSource)
    }

    override val observadorConectividad: ObservadorConectividad by lazy {
        ObservadorConectividad(context.applicationContext)
    }
}