package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.apiservice.TokenManager
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.DataUser
import com.example.ternakku.modeldata.ErrorResponse
import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

sealed class HasilApi<out T> {
    data class Sukses<T>(val data: T, val pesan: String = "") : HasilApi<T>()
    data class Gagal(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : HasilApi<Nothing>()
}

interface RepositoryTernak {
    fun isSudahLogin(): Boolean
    fun ambilUsername(): String
    fun logout()

    suspend fun login(email: String, password: String): HasilApi<DataUser>
    suspend fun register(username: String, email: String, password: String): HasilApi<String>

    suspend fun getSemuaHewan(search: String? = null): HasilApi<List<DataHewan>>
    suspend fun getSatuHewan(id: Int): HasilApi<DataHewan>
    suspend fun tambahHewan(request: RequestHewan): HasilApi<DataHewan>
    suspend fun editHewan(id: Int, request: RequestHewan): HasilApi<DataHewan>
    suspend fun hapusHewan(id: Int): HasilApi<String>
}

class JaringanRepositoryTernak(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager,
    private val jsonConfig: Json
) : RepositoryTernak {

    override fun isSudahLogin(): Boolean = tokenManager.isSudahLogin()

    override fun ambilUsername(): String = tokenManager.ambilUsername() ?: "Pengguna"

    override fun logout() {
        tokenManager.hapusSesi()
    }

    override suspend fun login(email: String, password: String): HasilApi<DataUser> {
        return eksekusiAman(cekSesiBerakhir = false) {
            val response = serviceApiTernak.login(RequestLogin(email.trim(), password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenManager.simpanSesi(
                    token = body.token,
                    username = body.user.username,
                    userId = body.user.id
                )
                HasilApi.Sukses(body.user, body.message)
            } else {
                HasilApi.Gagal(ambilPesanError(response))
            }
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): HasilApi<String> {
        return eksekusiAman(cekSesiBerakhir = false) {
            val response = serviceApiTernak.register(
                RequestRegister(username.trim(), email.trim(), password)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                HasilApi.Sukses(body.message, body.message)
            } else {
                HasilApi.Gagal(ambilPesanError(response))
            }
        }
    }

    override suspend fun getSemuaHewan(search: String?): HasilApi<List<DataHewan>> {
        return eksekusiAman(cekSesiBerakhir = true) {
            val kataKunci = search?.trim()?.ifBlank { null }
            val response = serviceApiTernak.getSemuaHewan(kataKunci)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                HasilApi.Sukses(body.data, body.message)
            } else {
                buatHasilGagal(response, cekSesiBerakhir = true)
            }
        }
    }

    override suspend fun getSatuHewan(id: Int): HasilApi<DataHewan> {
        return eksekusiAman(cekSesiBerakhir = true) {
            val response = serviceApiTernak.getSatuHewan(id)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                HasilApi.Sukses(body.data, body.message)
            } else {
                buatHasilGagal(response, cekSesiBerakhir = true)
            }
        }
    }

    override suspend fun tambahHewan(request: RequestHewan): HasilApi<DataHewan> {
        return eksekusiAman(cekSesiBerakhir = true) {
            val response = serviceApiTernak.tambahHewan(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                HasilApi.Sukses(body.data, body.message)
            } else {
                buatHasilGagal(response, cekSesiBerakhir = true)
            }
        }
    }

    override suspend fun editHewan(id: Int, request: RequestHewan): HasilApi<DataHewan> {
        return eksekusiAman(cekSesiBerakhir = true) {
            val response = serviceApiTernak.editHewan(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                HasilApi.Sukses(body.data, body.message)
            } else {
                buatHasilGagal(response, cekSesiBerakhir = true)
            }
        }
    }

    override suspend fun hapusHewan(id: Int): HasilApi<String> {
        return eksekusiAman(cekSesiBerakhir = true) {
            val response = serviceApiTernak.hapusHewan(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                HasilApi.Sukses(body.message, body.message)
            } else {
                buatHasilGagal(response, cekSesiBerakhir = true)
            }
        }
    }

    private suspend fun <T> eksekusiAman(
        cekSesiBerakhir: Boolean,
        aksi: suspend () -> HasilApi<T>
    ): HasilApi<T> {
        return try {
            aksi()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            HasilApi.Gagal("Tidak dapat terhubung ke server. Pastikan backend sedang berjalan.")
        } catch (e: Exception) {
            HasilApi.Gagal(e.localizedMessage ?: "Terjadi kesalahan tidak terduga.")
        }
    }

    private fun buatHasilGagal(response: Response<*>, cekSesiBerakhir: Boolean): HasilApi.Gagal {
        val sesiHabis = cekSesiBerakhir && (response.code() == 401 || response.code() == 403)
        if (sesiHabis) {
            tokenManager.hapusSesi()
        }
        return HasilApi.Gagal(
            pesan = ambilPesanError(response),
            isSesiBerakhir = sesiHabis
        )
    }

    private fun ambilPesanError(response: Response<*>): String {
        val rawError = response.errorBody()?.string()
        if (!rawError.isNullOrBlank()) {
            try {
                val parsed = jsonConfig.decodeFromString<ErrorResponse>(rawError)
                if (!parsed.message.isNullOrBlank()) {
                    return parsed.message
                }
                val pesanValidasi = parsed.errors?.firstOrNull()?.msg
                if (!pesanValidasi.isNullOrBlank()) {
                    return pesanValidasi
                }
            } catch (_: Exception) {
            }
        }
        return "Permintaan gagal (Kode HTTP ${response.code()})"
    }
}