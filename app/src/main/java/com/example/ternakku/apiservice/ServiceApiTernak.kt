package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.RequestHewan
import com.example.ternakku.modeldata.RequestLogin
import com.example.ternakku.modeldata.RequestRegister
import com.example.ternakku.modeldata.ResponseListHewan
import com.example.ternakku.modeldata.ResponseLogin
import com.example.ternakku.modeldata.ResponsePesan
import com.example.ternakku.modeldata.ResponseRegister
import com.example.ternakku.modeldata.ResponseSingleHewan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiTernak {
    @POST("auth/register")
    suspend fun register(@Body request: RequestRegister): Response<ResponseRegister>

    @POST("auth/login")
    suspend fun login(@Body request: RequestLogin): Response<ResponseLogin>

    @GET("hewan")
    suspend fun getSemuaHewan(
        @Query("search") search: String? = null
    ): Response<ResponseListHewan>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): Response<ResponseSingleHewan>

    @POST("hewan")
    suspend fun tambahHewan(@Body request: RequestHewan): Response<ResponseSingleHewan>

    @PUT("hewan/{id}")
    suspend fun editHewan(
        @Path("id") id: Int,
        @Body request: RequestHewan
    ): Response<ResponseSingleHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): Response<ResponsePesan>
}