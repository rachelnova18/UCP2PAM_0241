package com.example.ternakku.data.model

// Cetakan data (JSON) yang dikirim ke backend saat Login
data class LoginRequest(
    val email: String,
    val password: String
)

// Cetakan data (JSON) yang dikirim ke backend saat Register
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Cetakan data profil user (Data Transfer Object) yang diterima dari backend
data class UserDto(
    val id: String,
    val username: String
)

// Cetakan balasan (Response) dari backend setelah proses Login
data class LoginResponse(
    val message: String,
    val token: String?,// Nullable (?) karena jika login gagal, token tidak dikirim
    val user: UserDto? // Nullable (?) karena jika login gagal, data user kosong
)

// Cetakan balasan (Response) dari backend setelah proses Register
data class RegisterResponse(
    val message: String
)