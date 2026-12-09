package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import org.json.JSONObject

// Jembatan tunggal antara ViewModel dengan ApiService (backend) dan TokenManager (lokal)
class TernakRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    // Mengambil pesan "message" dari JSON error backend agar mudah dibaca pengguna
    private fun parseError(errorBody: String?): String {
        return try {
            val json = JSONObject(errorBody ?: "{}")
            json.optString("message", "Terjadi kesalahan pada server")
        } catch (e: Exception) {
            "Terjadi kesalahan jaringan"
        }
    }

    // Mendaftarkan akun baru ke backend dan mengembalikan pesan hasil dalam bentuk Result
    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = api.register(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    // Memproses login; jika berhasil dan ada token, otomatis menyimpan sesi ke TokenManager
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (!body.token.isNullOrEmpty()) {
                    tokenManager.saveSession(body.token, body.user?.username ?: "User")
                }
                Result.success(body)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    // Mengambil seluruh daftar hewan ternak dari backend (default list kosong jika null)
    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = api.getAllHewan()
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.localizedMessage}"))
        }
    }

    // Mengirim data hewan baru ke backend (POST)
    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = api.createHewan(request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Berhasil menambah data")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan data: ${e.localizedMessage}"))
        }
    }

    // Memperbarui data hewan berdasarkan ID di backend (PUT)
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val response = api.updateHewan(id, request)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Berhasil memperbarui data")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data: ${e.localizedMessage}"))
        }
    }

    // Menghapus data hewan berdasarkan ID di backend (DELETE)
    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = api.deleteHewan(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.localizedMessage}"))
        }
    }

    // Fungsi pengelola sesi lokal (diteruskan ke TokenManager)
    fun logout() = tokenManager.clearSession()
    fun isLoggedIn(): Boolean = !tokenManager.getToken().isNullOrEmpty()
    fun getUsername(): String = tokenManager.getUsername()
}