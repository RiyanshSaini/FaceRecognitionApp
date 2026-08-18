package com.example.ui.di

import com.example.ui.viewmodels.GalleryViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module


val uiModule = module {
    viewModel { GalleryViewModel(get()) }
}