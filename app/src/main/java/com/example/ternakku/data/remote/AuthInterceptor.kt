package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

// Interceptor OkHttp untuk menyisipkan token JWT secara otomatis di setiap request API
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    // Dijalankan otomatis sebelum request dikirim ke server backend
    override fun intercept(chain: Interceptor.Chain): Response {
        // Mengambil request asli dan membuka mode edit (builder) untuk menambah header
        val requestBuilder = chain.request().newBuilder()
        // Jika token tersedia (user sudah login), sisipkan ke header Authorization
        tokenManager.getToken()?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        // Lanjutkan pengiriman request yang sudah diperbarui ke server
        return chain.proceed(requestBuilder.build())
    }
}