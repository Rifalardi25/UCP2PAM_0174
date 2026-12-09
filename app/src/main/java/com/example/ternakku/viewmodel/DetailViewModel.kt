package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.HasilApi
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val pesan: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var isMenghapus by mutableStateOf(false)
        private set

    var pesanErrorHapus by mutableStateOf<String?>(null)
        private set

    var isSesiBerakhir by mutableStateOf(false)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            pesanErrorHapus = null

            when (val hasil = repositoryTernak.getSatuHewan(idHewan)) {
                is HasilApi.Sukses -> {
                    statusUIDetail = StatusUIDetail.Success(satuHewan = hasil.data)
                }
                is HasilApi.Gagal -> {
                    if (hasil.isSesiBerakhir) {
                        isSesiBerakhir = true
                    }
                    statusUIDetail = StatusUIDetail.Error(hasil.pesan)
                }
            }
        }
    }

    fun hapusSatuHewan(onBerhasil: () -> Unit) {
        viewModelScope.launch {
            isMenghapus = true
            pesanErrorHapus = null

            when (val hasil = repositoryTernak.hapusHewan(idHewan)) {
                is HasilApi.Sukses -> {
                    isMenghapus = false
                    onBerhasil()
                }
                is HasilApi.Gagal -> {
                    isMenghapus = false
                    if (hasil.isSesiBerakhir) {
                        isSesiBerakhir = true
                    }
                    pesanErrorHapus = hasil.pesan
                }
            }
        }
    }

    fun resetStatusSesi() {
        isSesiBerakhir = false
    }
}