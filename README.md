# TernakKU - Sistem Manajemen Peternakan (UCP 2 PAM)

Aplikasi mobile berbasis Android (Kotlin & Jetpack Compose) dengan arsitektur MVVM yang terintegrasi dengan RESTful API (Node.js, Express, Sequelize, MySQL) untuk mengelola katalog hewan ternak.

## Struktur Branch Repository
* **`main`**: Source code aplikasi Android Mobile (Kotlin, Jetpack Compose, Retrofit, Navigation Compose).
* **`backend`**: Source code RESTful API Server (Node.js, Express.js, MySQL, JWT Authentication).

## Fitur Utama & Keamanan
1. **Authentication & Authorization (JWT 2 Layer)**:
   * Register & Login menggunakan `email` dan `password`.
   * Penyimpanan token sesi secara lokal menggunakan `SharedPreferences` (`TokenManager`).
   * Otomatisasi penyisipan header `Authorization: Bearer <token>` pada setiap request melalui `AuthInterceptor`.
   * Fitur Logout untuk menghapus sesi pengguna.
2. **Manajemen Katalog Ternak (CRUDS)**:
   * **Create**: Menambahkan data hewan ternak baru (nama, jenis, tanggal lahir, harga, status).
   * **Read**: Menampilkan daftar katalog ternak.
   * **Update**: Memperbarui informasi dan status ketersediaan ternak (`tersedia` / `terjual`).
   * **Delete**: Menghapus data ternak dengan dialog konfirmasi.
   * **Search**: Pencarian real-time berdasarkan nama, jenis, atau status ternak.

## Cara Menjalankan Proyek
1. **Database**: Aktifkan Apache & MySQL di XAMPP, pastikan database `ternak` tersedia.
2. **Backend (`branch: backend`)**:
   ```bash
   npm install
   npm start
