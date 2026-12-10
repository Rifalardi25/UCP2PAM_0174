package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toRequestHewan
import com.example.ternakku.modeldata.toUiStateHewan
import com.example.ternakku.repositori.HasilApi
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoadingAwal by mutableStateOf(true)
        private set

    var isMenyimpan by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var isSesiBerakhir by mutableStateOf(false)
        private set

    init {
        muatDataEdit()
    }

    fun muatDataEdit() {
        viewModelScope.launch {
            isLoadingAwal = true
            pesanError = null

            when (val hasil = repositoryTernak.getSatuHewan(idHewan)) {
                is HasilApi.Sukses -> {
                    uiStateHewan = hasil.data.toUiStateHewan(isEntryValid = true)
                    isLoadingAwal = false
                }
                is HasilApi.Gagal -> {
                    isLoadingAwal = false
                    if (hasil.isSesiBerakhir) {
                        isSesiBerakhir = true
                    }
                    pesanError = hasil.pesan
                }
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = cekFormTerisi(detailHewan)
        )
        pesanError = null
    }

    private fun cekFormTerisi(detail: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return detail.nama.isNotBlank() &&
                detail.jenis.isNotBlank() &&
                detail.harga.isNotBlank()
    }

    private fun isNamaHewanValid(nama: String): Boolean {
        val namaBersih = nama.trim()
        val polaWhitelist = Regex("^[a-zA-Z0-9\\s\\-/().]+$")
        return polaWhitelist.matches(namaBersih) && namaBersih.any { it.isLetterOrDigit() }
    }

    private fun isJenisHewanValid(jenis: String): Boolean {
        val jenisBersih = jenis.trim()
        val polaWhitelist = Regex("^[a-zA-Z0-9\\s\\-()]+$")
        return polaWhitelist.matches(jenisBersih) && jenisBersih.any { it.isLetter() }
    }

    private fun validasiDetail(detail: DetailHewan): String? {
        val hargaAngka = detail.harga.trim().toIntOrNull()
        val tanggal = detail.tanggalLahir.trim()

        return when {
            detail.nama.isBlank() -> "Nama hewan wajib diisi"
            !isNamaHewanValid(detail.nama) ->
                "Nama hewan hanya boleh berisi huruf, angka, spasi, dan simbol - / ( ) ."
            detail.jenis.isBlank() -> "Jenis hewan wajib diisi"
            !isJenisHewanValid(detail.jenis) ->
                "Jenis hewan harus mengandung huruf dan tidak boleh memakai simbol aneh"
            hargaAngka == null || hargaAngka <= 0 -> "Harga harus berupa angka lebih dari 0"
            tanggal.isNotEmpty() && !isFormatTanggalValid(tanggal) ->
                "Format tanggal lahir harus YYYY-MM-DD (contoh: 2024-05-20)"
            detail.status !in listOf("tersedia", "terjual") ->
                "Status harus tersedia atau terjual"
            else -> null
        }
    }

    private fun isFormatTanggalValid(tanggal: String): Boolean {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tanggal)) return false
        return try {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            formatter.isLenient = false
            formatter.parse(tanggal) != null
        } catch (_: Exception) {
            false
        }
    }

    fun editSatuHewan(onBerhasil: () -> Unit) {
        val detail = uiStateHewan.detailHewan
        val errorValidasi = validasiDetail(detail)
        if (errorValidasi != null) {
            pesanError = errorValidasi
            return
        }

        viewModelScope.launch {
            isMenyimpan = true
            pesanError = null

            when (val hasil = repositoryTernak.editHewan(idHewan, detail.toRequestHewan())) {
                is HasilApi.Sukses -> {
                    isMenyimpan = false
                    onBerhasil()
                }
                is HasilApi.Gagal -> {
                    isMenyimpan = false
                    if (hasil.isSesiBerakhir) {
                        isSesiBerakhir = true
                    }
                    pesanError = hasil.pesan
                }
            }
        }
    }

    fun resetStatusSesi() {
        isSesiBerakhir = false
    }
}