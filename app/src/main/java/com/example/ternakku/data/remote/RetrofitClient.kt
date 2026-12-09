package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton pusat konfigurasi Retrofit untuk koneksi ke server backend
object RetrofitClient {
    // Alamat utama API backend lokal (terhubung ke emulator lewat adb reverse)
    private const val BASE_URL = "http://127.0.0.1:3000/api/v1/"

    // Merakit OkHttpClient & Retrofit untuk menghasilkan objek ApiService
    fun create(tokenManager: TokenManager): ApiService {
        // Mencetak detail request & response JSON di Logcat untuk debugging
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Memasang AuthInterceptor (token JWT) dan Logging ke mesin OkHttp
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(logging)
            .build()

        // Membangun instance Retrofit lengkap dengan konverter JSON (Gson)
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}