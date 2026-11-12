# UMKM StokKu - Backend (0007_API_StokKu)

Backend REST API untuk aplikasi UMKM StokKu (Aplikasi Pencatatan Stok Barang Sembako Berbasis Android).

## Tech Stack
- Node.js (v20 LTS)
- Express.js
- MySQL 8.0 (driver `mysql2`)
- JSON Web Token (JWT) & `bcrypt`
- `cors` & `dotenv`

## Fitur Utama
1. **Autentikasi & Otorisasi**: Register, login, refresh token, logout, serta otorisasi berbasis peran (Admin & Staf).
2. **Dashboard**: Ringkasan metrik stok, status kritis, dan transaksi terbaru.
3. **CRUDS Master Data**: Manajemen Kategori, Supplier, dan Barang dengan validasi satuan curah (`kg`, `liter`) dan kemasan (`karung`, `sak`, `dus`, `pack`, `pcs`, `butir`).
4. **Transaksi Stok**: Pencatatan Stok Masuk dan Stok Keluar dengan transaksi database atomik dan update bersyarat stok.
5. **Manajemen Pengguna**: Pengelolaan akun pengguna khusus Admin.
6. **Laporan & Profil**: Laporan stok, valuasi, stok masuk, stok keluar (dengan filter rentang tanggal), serta manajemen profil dan kata sandi pengguna.

## Ringkasan Endpoint API

### Autentikasi
| Method | Endpoint | Akses | Deskripsi |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Publik | Registrasi akun staf baru |
| `POST` | `/api/auth/login` | Publik | Login dan mendapatkan access & refresh token |
| `POST` | `/api/auth/refresh` | Publik | Memperbarui access token menggunakan refresh token |
| `POST` | `/api/auth/logout` | JWT | Logout pengguna |

### Dashboard
| Method | Endpoint | Akses | Deskripsi |
| --- | --- | --- | --- |
| `GET` | `/api/dashboard` | JWT | Ringkasan metrik stok, barang kritis, dan transaksi terbaru |

### Master Data (Kategori, Supplier, Barang)
| Method | Endpoint | Akses | Deskripsi |
| --- | --- | --- | --- |
| `GET` | `/api/categories` | JWT | Daftar kategori barang |
| `GET` | `/api/categories/:id` | JWT | Detail kategori barang |
| `POST` | `/api/categories` | Admin | Tambah kategori barang |
| `PUT` | `/api/categories/:id` | Admin | Perbarui kategori barang |
| `DELETE` | `/api/categories/:id` | Admin | Hapus kategori barang |
| `GET` | `/api/suppliers` | JWT | Daftar supplier |
| `GET` | `/api/suppliers/:id` | JWT | Detail supplier |
| `POST` | `/api/suppliers` | Admin | Tambah supplier |
| `PUT` | `/api/suppliers/:id` | Admin | Perbarui supplier |
| `DELETE` | `/api/suppliers/:id` | Admin | Hapus supplier |
| `GET` | `/api/items` | JWT | Daftar barang |
| `GET` | `/api/items/:id` | JWT | Detail barang |
| `POST` | `/api/items` | Admin | Tambah barang |
| `PUT` | `/api/items/:id` | Admin | Perbarui barang |
| `DELETE` | `/api/items/:id` | Admin | Hapus barang |

### Transaksi Stok
| Method | Endpoint | Akses | Deskripsi |
| --- | --- | --- | --- |
| `GET` | `/api/stock-ins` | JWT | Riwayat transaksi stok masuk |
| `POST` | `/api/stock-ins` | JWT | Catat transaksi stok masuk |
| `GET` | `/api/stock-outs` | JWT | Riwayat transaksi stok keluar |
| `POST` | `/api/stock-outs` | JWT | Catat transaksi stok keluar |

### Pengguna (Khusus Admin)
| Method | Endpoint | Akses | Deskripsi |
| --- | --- | --- | --- |
| `GET` | `/api/users` | Admin | Daftar pengguna |
| `POST` | `/api/users` | Admin | Tambah pengguna |
| `PUT` | `/api/users/:id` | Admin | Perbarui data pengguna |
| `DELETE` | `/api/users/:id` | Admin | Hapus pengguna |

### Laporan & Profil
| Method | Endpoint | Akses | Deskripsi |
| --- | --- | --- | --- |
| `GET` | `/api/reports` | JWT | Laporan berdasarkan query `type` (`stock`, `valuation`, `stock-in`, `stock-out`) |
| `GET` | `/api/reports/:type` | JWT | Laporan berdasarkan parameter `type` dengan filter tanggal opsional (`from`/`to` atau `start_date`/`end_date`) |
| `GET` | `/api/profile` | JWT | Lihat profil pengguna yang sedang login |
| `PUT` | `/api/profile` | JWT | Perbarui data profil pengguna |
| `PUT` | `/api/profile/password` | JWT | Ubah kata sandi pengguna |

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan backend UMKM StokKu berdasarkan riwayat git commit (14–27 Desember 2026):

📅 **Minggu 1 (14–20 Desember 2026 — Inisialisasi & Basis Data)**
- **14 Des 2026** (`6935ade`): Inisialisasi proyek, konfigurasi dependensi (`package.json`, `package-lock.json`, `.gitignore`), dan dokumentasi awal `README.md`.
- **16 Des 2026** (`d56760c`): Menambahkan skema basis data MySQL (`schema.sql`) untuk tabel-tabel utama StokKu.
- **19 Des 2026** (`16d0b99`): Menambahkan konfigurasi koneksi basis data (`db.js`) dan skrip pengisian data awal demo (`seeder.js`).

📅 **Minggu 2 (21–27 Desember 2026 — Autentikasi, Layanan API & Dokumentasi)**
- **22 Des 2026** (`fbfd047`): Menambahkan middleware autentikasi JWT dan pembatasan akses peran admin (`middleware/auth.js`).
- **25 Des 2026** (`d45a6ea`): Menambahkan layanan utama server (`server.js`) untuk autentikasi, dasbor, master data, transaksi stok, manajemen pengguna, laporan, dan profil.
- **27 Des 2026**: Memperbarui dokumentasi `README.md` dengan ringkasan endpoint API lengkap dan progres mingguan.

## Cara Instalasi & Menjalankan
1. Clone repositori ini.
2. Buat file `.env` berdasarkan konfigurasi database Anda (variabel yang didukung: `PORT`, `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`, `DB_NAME`, `JWT_SECRET`, `JWT_REFRESH_SECRET`).
3. Jalankan `npm install` untuk memasang dependensi.
4. Buat database MySQL `stokku_db` dan impor `schema.sql`.
5. Jalankan `npm run seed` untuk mengisi data awal demo.
6. Jalankan `npm start` untuk memulai server (default port `3000`).
