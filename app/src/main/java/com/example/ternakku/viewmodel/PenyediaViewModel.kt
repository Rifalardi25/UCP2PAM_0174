package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernakKU

fun CreationExtras.aplikasiTernakKU(): AplikasiTernakKU = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernakKU
        )

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(aplikasiTernakKU().container.repositoryTernak)
        }
        initializer {
            RegisterViewModel(aplikasiTernakKU().container.repositoryTernak)
        }
        initializer {
            HomeViewModel(aplikasiTernakKU().container.repositoryTernak)
        }
        initializer {
            EntryViewModel(aplikasiTernakKU().container.repositoryTernak)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakKU().container.repositoryTernak
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakKU().container.repositoryTernak
            )
        }
    }
}