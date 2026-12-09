package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.HasilApi
import com.example.ternakku.repositori.RepositoryTernak
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    val isFormTerisi: Boolean
        get() = email.isNotBlank() && password.isNotBlank()

    fun updateEmail(nilai: String) {
        email = nilai
        pesanError = null
    }

    fun updatePassword(nilai: String) {
        password = nilai
        pesanError = null
    }

    fun login(onBerhasil: () -> Unit) {
        if (!isFormTerisi) {
            pesanError = "Email dan password wajib diisi"
            return
        }

        viewModelScope.launch {
            isLoading = true
            pesanError = null

            when (val hasil = repositoryTernak.login(email, password)) {
                is HasilApi.Sukses -> {
                    isLoading = false
                    onBerhasil()
                }
                is HasilApi.Gagal -> {
                    isLoading = false
                    pesanError = hasil.pesan
                }
            }
        }
    }
}