package edu.khokhlovvaleriy.appdummy.data.di

import android.content.Context
import edu.khokhlovvaleriy.appdummy.data.datasource.local.AppDatabase
import edu.khokhlovvaleriy.appdummy.data.datasource.local.LocalDataSource
import edu.khokhlovvaleriy.appdummy.data.repository.LibrosRepository

interface AppContainer {
    val librosRepository: LibrosRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    // by lazy: cada pieza se crea una sola vez, la primera vez que se usa
    private val database by lazy { AppDatabase.getDatabase(context) }
    private val localDataSource by lazy { LocalDataSource(database.libroDao()) }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource)
    }
}