package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import org.json.JSONObject

class TernakRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private fun parseError(errorBody: String?): String {
        return try {
            val json = JSONObject(errorBody ?: "{}")
            json.optString("message", "Terjadi kesalahan pada server")
        } catch (e: Exception) {
            "Terjadi kesalahan jaringan"
        }
    }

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

    fun logout() = tokenManager.clearSession()
    fun isLoggedIn(): Boolean = !tokenManager.getToken().isNullOrEmpty()
    fun getUsername(): String = tokenManager.getUsername()
}