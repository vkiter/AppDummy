package edu.khokhlovvaleriy.appdummy

import android.app.Application
import edu.khokhlovvaleriy.appdummy.data.di.AppContainer
import edu.khokhlovvaleriy.appdummy.data.di.DefaultAppContainer

class AppDummyApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}