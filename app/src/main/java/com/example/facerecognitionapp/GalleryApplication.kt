package com.example.facerecognitionapp

import android.app.Application
import com.example.data.di.dataModule
import com.example.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class GalleryApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@GalleryApplication)
            modules(dataModule, uiModule)
        }
    }
}