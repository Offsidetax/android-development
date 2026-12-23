package com.example.playlistmaker

import android.app.Application
import com.example.playlistmaker.data.di.repositoryModule
import com.example.playlistmaker.ui.view_model.SearchViewModel
import com.example.playlistmaker.ui.view_model.TrackViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApplication)
            val viewModelModule = module {
                viewModel {
                    SearchViewModel(get())
                }
                viewModel {
                    TrackViewModel(get())
                }
            }
            modules(repositoryModule, viewModelModule)
        }
    }
}