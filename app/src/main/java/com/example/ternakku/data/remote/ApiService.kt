package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import retrofit2.Response
import retrofit2.http.*

// Interface daftar endpoint REST API untuk Retrofit
interface ApiService {
    // Endpoint daftar akun baru (kirim data user lewat JSON Body)
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    // Endpoint login untuk mendapatkan token JWT
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // Mengambil seluruh daftar hewan ternak dari backend
    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    // Mengambil detail 1 hewan berdasarkan ID di URL (contoh: hewan/5)
    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanSingleResponse>

    // Menambahkan data hewan ternak baru
    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanSingleResponse>

    // Memperbarui data hewan berdasarkan ID di URL dan data baru di Body
    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    // Menghapus data hewan berdasarkan ID di URL
    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<DeleteResponse>
}