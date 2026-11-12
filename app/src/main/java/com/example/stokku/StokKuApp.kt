package com.example.stokku

import android.app.Application
import com.example.stokku.data.repository.AppContainer

class StokKuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
