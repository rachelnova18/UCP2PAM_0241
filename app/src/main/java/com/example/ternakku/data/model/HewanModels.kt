package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Cetakan data 1 hewan ternak lengkap (diterima dari database/backend)
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") // Menyamakan field JSON 'tanggal_lahir' dengan variabel Kotlin
    val tanggalLahir: String?,              // Nullable (?) agar tidak crash jika tanggal kosong
    val harga: Int,
    val status: String
)

// Cetakan data (JSON) yang dikirim ke backend saat Tambah (POST) atau Edit (PUT)
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

// Cetakan balasan (Response) dari backend saat mengambil daftar banyak hewan (GET)
data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>?
)

// Cetakan balasan (Response) dari backend saat mengembalikan 1 data hewan (POST/PUT)
data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan?
)

// Cetakan balasan (Response) dari backend setelah menghapus data hewan (DELETE)
data class DeleteResponse(
    val success: Boolean,
    val message: String?
)