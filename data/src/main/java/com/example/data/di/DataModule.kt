package com.example.data.di

import android.content.Context
import androidx.room.Room
import com.example.data.datasource.FaceDetectionDataSource
import com.example.data.local.AppDatabase
import com.example.data.repository.GalleryRepositoryImpl
import com.example.domain.repo.GalleryRepository
import com.example.facerecognitionapp.data.datasource.MediaStoreDataSource
import org.koin.dsl.module

val dataModule = module {
    single {
        Room.databaseBuilder<AppDatabase>(
            get<Context>(),
            AppDatabase::class.java,
            "face_recognition_db"
        ).build()
    }
    single { get<AppDatabase>().faceCacheDao() }
    single { MediaStoreDataSource(get()) }
    single { FaceDetectionDataSource(get()) }
    single<GalleryRepository> { GalleryRepositoryImpl(get(), get() , get()) }
}