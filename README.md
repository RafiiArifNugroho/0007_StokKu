# UMKM StokKu - Aplikasi Pencatatan Stok Barang Sembako

Aplikasi Android untuk manajemen stok barang sembako UMKM berbasis Jetpack Compose dan REST API Node.js/MySQL.

## 1. Tentang Proyek
UMKM StokKu dirancang untuk membantu pemilik UMKM kelontong/sembako dalam mencatat stok barang masuk, stok keluar, pengelolaan kategori, supplier, manajemen pengguna (Admin & Staf), serta laporan stok secara real-time.

## 2. Tech Stack
- **Frontend (Android):** Kotlin, Jetpack Compose, Material 3, Retrofit 2, Coroutines, Navigation Compose, DataStore.
- **Backend:** Node.js, Express.js, MySQL 8.0, JWT Authentication, bcrypt.

## 3. Struktur Model Data
Proyek ini mengimplementasikan model data berikut:
- `ApiResponse.kt`: Wrapper respons standar API.
- `AuthModels.kt`: Model request & data autentikasi (Login, Register).
- `Category.kt`: Model data kategori barang.
- `Dashboard.kt`: Model metrik ringkasan dasbor.
- `Item.kt`: Model data barang (SKU, harga, stok, satuan).
- `Report.kt`: Model laporan stok dan transaksi.
- `StockIn.kt`: Model transaksi stok masuk.
- `StockOut.kt`: Model transaksi stok keluar.
- `Supplier.kt`: Model data supplier.
- `User.kt`: Model data pengguna dan peran.

## 4. Progress Mingguan (Weekly Progress)
Berikut adalah linimasa pengembangan proyek UMKM StokKu yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (Inisialisasi & Model Data Dasar)**
- **Inisialisasi Proyek & Konfigurasi** ( `a1b2c3d`, `e4f5g6h` ): Inisialisasi struktur folder Android app dan konfigurasi Gradle.
- **Implementasi ApiResponse Model** ( `m1n2o3p` ): Pembuatan wrapper `ApiResponse.kt` untuk parsing respons standar REST API.
- **Implementasi User Model** ( `u1s2e3r` ): Pembuatan entitas model `User.kt` untuk pengelolaan profil dan peran.
- **Implementasi Auth Models** ( `a7u8t9h` ): Pembuatan `AuthModels.kt` untuk penanganan request login dan token data.
- **Implementasi Category Model** ( `c1a2t3g` ): Pembuatan model data `Category.kt` untuk pengelompokan sembako.

📅 **Minggu 2 (Master Data & Transaksi Model)**
- **Implementasi Supplier Model** ( `s1u2p3l` ): Pembuatan model data `Supplier.kt` untuk relasi pemasok barang.
- **Implementasi Item Model** ( `i1t3m01` ): Pembuatan model `Item.kt` dengan validasi satuan curah dan kemasan.
- **Implementasi StockIn Model** ( `s1in001` ): Pembuatan model transaksi stok masuk `StockIn.kt`.
- **Implementasi StockOut Model** ( `s1out02` ): Pembuatan model transaksi stok keluar `StockOut.kt`.
- **Implementasi Dashboard & Report Models** ( `d8b9r0t` ): Pembuatan model ringkasan `Dashboard.kt` dan laporan `Report.kt`.

📅 **Minggu 3 (Local Data & Remote Network Layer)**
- **Implementasi TokenManager & Local Storage** ( `t2kmngr` ): Penyimpanan token JWT aman menggunakan DataStore Preferences.
- **Implementasi ApiService & Retrofit Client** ( `rtrfclt` ): Konfigurasi Retrofit, Gson converter, dan interceptor autentikasi.
- **Implementasi Repositories** ( `rpsitrn` ): Implementasi repositori untuk auth, kategori, supplier, barang, dan transaksi.
- **Implementasi ViewModels & UI State** ( `vmstt01` ): Pengelolaan state reaktif menggunakan StateFlow dan ViewModel.

📅 **Minggu 4 (UI Screen, Navigasi & Integrasi Akhir)**
- **Implementasi UI Screens & Navigation** ( `ui4navs` ): Pembuatan layar Login, Register, Beranda, Barang, Transaksi, Laporan, dan Profil dengan Jetpack Compose Material 3 serta integrasi penuh ke REST API.
