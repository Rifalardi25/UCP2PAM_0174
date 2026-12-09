package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class RequestHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

@Serializable
data class ResponseListHewan(
    val success: Boolean,
    val message: String,
    val data: List<DataHewan> = emptyList()
)

@Serializable
data class ResponseSingleHewan(
    val success: Boolean,
    val message: String,
    val data: DataHewan? = null
)

@Serializable
data class ResponsePesan(
    val success: Boolean,
    val message: String
)

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

fun DetailHewan.toRequestHewan(): RequestHewan = RequestHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.trim().toIntOrNull() ?: 0,
    status = status.ifBlank { "tersedia" }
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)