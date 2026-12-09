package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

@Serializable
data class RequestRegister(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class DataUser(
    val id: String,
    val username: String,
    val email: String? = null
)

@Serializable
data class ResponseLogin(
    val message: String,
    val token: String,
    val user: DataUser
)

@Serializable
data class ResponseRegister(
    val message: String,
    val data: DataUser? = null
)

@Serializable
data class ValidationError(
    val msg: String = ""
)

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<ValidationError>? = null
)