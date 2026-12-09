package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.HasilApi
import com.example.ternakku.repositori.RepositoryTernak
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isSesiBerakhir by mutableStateOf(false)
        private set

    val username: String
        get() = repositoryTernak.ambilUsername()

    private var searchJob: Job? = null

    init {
        loadHewan()
    }

    fun loadHewan(kataKunci: String = searchQuery) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            eksekusiMuatHewan(kataKunci)
        }
    }

    fun onSearchQueryChange(queryBaru: String) {
        searchQuery = queryBaru
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            statusUiHewan = StatusUiHewan.Loading
            eksekusiMuatHewan(queryBaru)
        }
    }

    private suspend fun eksekusiMuatHewan(kataKunci: String) {
        when (val hasil = repositoryTernak.getSemuaHewan(kataKunci)) {
            is HasilApi.Sukses -> {
                statusUiHewan = StatusUiHewan.Success(hasil.data)
            }
            is HasilApi.Gagal -> {
                if (hasil.isSesiBerakhir) {
                    isSesiBerakhir = true
                }
                statusUiHewan = StatusUiHewan.Error(hasil.pesan)
            }
        }
    }

    fun logout() {
        searchJob?.cancel()
        repositoryTernak.logout()
    }

    fun resetStatusSesi() {
        isSesiBerakhir = false
    }
}