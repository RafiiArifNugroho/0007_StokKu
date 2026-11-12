# UMKM StokKu - Aplikasi Pencatatan Stok Barang Sembako

Aplikasi Android berbasis Jetpack Compose dan REST API Node.js/MySQL untuk manajemen stok barang sembako UMKM.

## 1. Tentang Proyek
UMKM StokKu dirancang untuk membantu pemilik UMKM kelontong/sembako dalam mencatat stok barang masuk, stok keluar, pengelolaan kategori, supplier, manajemen pengguna (Admin & Staf), serta laporan stok secara real-time.

## 2. Tech Stack
- **Frontend (Android):** Kotlin, Jetpack Compose, Material 3, Retrofit 2, Coroutines, Navigation Compose, DataStore Preferences.
- **Backend:** Node.js, Express.js, MySQL 8.0, JWT Authentication, bcrypt.

## 3. Struktur Proyek
- `app/src/main/java/com/example/stokku/data/model/`: Entitas data model (User, Item, Category, Supplier, StockIn, StockOut, Dashboard, Report, AuthModels, ApiResponse).
- `app/src/main/java/com/example/stokku/data/local/`: Penyimpanan lokal (TokenManager DataStore & ReportFileManager).
- `app/src/main/java/com/example/stokku/data/remote/`: Layanan REST API (RetrofitClient, ApiService, Interceptor, Authenticator).
- `app/src/main/java/com/example/stokku/data/repository/`: Repositori data bisnis.
- `app/src/main/java/com/example/stokku/viewmodel/`: Pengelolaan StateUI dan logika aplikasi.
- `app/src/main/java/com/example/stokku/ui/`: Tampilan antarmuka (Screens, Components, Navigation, Theme).
- `backend/`: Server REST API Express.js & skema database MySQL (`schema.sql` & `seeder.js`).

## 4. Progress Mingguan (Weekly Progress)
Berikut adalah linimasa pengembangan proyek StokKu yang direkonstruksi secara riil berdasarkan riwayat git commit (12 November 2026 - 29 Desember 2026):

📅 **Minggu 1 (12 November 2026 - 18 November 2026)**
- **Inisialisasi & Fondasi Dasar**: Setup Gradle, struktur proyek, file AndroidManifest, `StokKuApp.kt`, `MainActivity.kt`, serta skema tema UI Material 3.

📅 **Minggu 2 (19 November 2026 - 25 November 2026)**
- **Utilitas & Komponen Reusable**: Pembuatan `FormatUtils.kt`, komponen `ConfirmDeleteDialog`, `EmptyState`, `ErrorRetry`, `LoadingIndicator`, `SearchField`, dan `StockStatusBadge`.

📅 **Minggu 3 (26 November 2026 - 2 Desember 2026)**
- **Navigasi & Layar Utama**: Pembuatan `StokKuTopAppBar`, `BottomNavBar`, `Screen.kt`, `StokKuNavGraph.kt`, `SplashScreen.kt`, `LoginScreen.kt`, dan `RegisterScreen.kt`.

📅 **Minggu 4 (3 Desember 2026 - 9 Desember 2026)**
- **Layar Dasbor & Master Data**: Pembuatan `BerandaScreen.kt`, `BarangScreen.kt`, `KategoriScreen.kt` (dengan pemisahan tombol edit), dan `SupplierScreen.kt`.

📅 **Minggu 5 (10 Desember 2026 - 16 Desember 2026)**
- **Layar Transaksi & Laporan**: Pembuatan `TransaksiScreen.kt`, `StokMasukScreen.kt`, `StokKeluarScreen.kt`, `LaporanScreen.kt`, `ProfilScreen.kt`, dan `UserManagementScreen.kt`.

📅 **Minggu 6 (17 Desember 2026 - 23 Desember 2026)**
- **Remote Network & Arsitektur Data**: Implementasi `ApiService.kt`, `RetrofitClient.kt`, Interceptors, seluruh Repositori, ViewModels, dan `ViewModelFactory.kt`.

📅 **Minggu 7 (24 Desember 2026 - 29 Desember 2026)**
- **Backend API & Dokumentasi Proyek**: Pembuatan REST API Express.js (`server.js`, `schema.sql`, `seeder.js`), penyesuaian koneksi `BASE_URL`, dan finalisasi dokumentasi proyek pada `README.md`.
