package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.HasilApi
import com.example.ternakku.repositori.RepositoryTernak
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    val isFormTerisi: Boolean
        get() = username.isNotBlank() && email.isNotBlank() && password.isNotBlank()

    fun updateUsername(nilai: String) {
        username = nilai
        pesanError = null
    }

    fun updateEmail(nilai: String) {
        email = nilai
        pesanError = null
    }

    fun updatePassword(nilai: String) {
        password = nilai
        pesanError = null
    }

    private fun validasiInput(): String? {
        val usernameBersih = username.trim()
        val emailBersih = email.trim()
        val polaEmail = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        return when {
            usernameBersih.length < 3 -> "Username minimal 3 karakter"
            usernameBersih.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !polaEmail.matches(emailBersih) -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }

    fun register(onBerhasil: () -> Unit) {
        val errorValidasi = validasiInput()
        if (errorValidasi != null) {
            pesanError = errorValidasi
            return
        }

        viewModelScope.launch {
            isLoading = true
            pesanError = null

            when (val hasil = repositoryTernak.register(username, email, password)) {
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