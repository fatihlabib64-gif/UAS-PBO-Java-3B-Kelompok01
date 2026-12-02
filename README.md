# CleanRideWash — Sistem Manajemen Car Wash & Auto Detailing

> **UAS Pemrograman Berorientasi Objek (`SYS61516`)**  
> Program Studi S1 Sistem Informasi · Fakultas Ilmu Komputer · Universitas Singaperbangsa Karawang (UNSIKA)  
> Semester Gasal TA 2026/2027 · Dosen Pengampu: **Taufik Ridwan**

---

## Identitas Tim

| Nama Lengkap | NIM | Kelas | Kelompok |
| --- | --- | --- | --- |
| **Muhammad Fatih Labib** | `2510631250071` | 3B | 01 |
| **Asfa Zikry Al Fathir** | `2510631250026` | 3B | 01 |

---

## Ringkasan Aplikasi

**CleanRideWash** adalah aplikasi desktop berbasis **Java Swing** dan **MySQL/MariaDB (via JDBC)** yang dirancang untuk membantu operasional harian usaha *car wash* dan *auto detailing*.

### Fitur Utama
- **Antrean Otomatis & Estimasi Selesai:** Mengatur antrean kendaraan beserta estimasi waktu pengerjaan dan pembaruan status (*Menunggu*, *Sedang Dicuci*, *Selesai*).
- **Manajemen Paket Layanan:** Mendukung layanan *Reguler*, *Hydraulic*, dan *Nano Coating* dengan perhitungan harga serta durasi yang disesuaikan.
- **Penugasan Washer:** Menugaskan *washer* sesuai spesialisasi layanan dan ketersediaan.
- **Riwayat Pelanggan & Pencarian:** Mencatat riwayat transaksi serta mendukung pencarian berdasarkan nama pelanggan, nomor plat, atau nomor HP.
- **Autentikasi Berbasis Peran (`ADMIN` / `KASIR`):** Pengaturan hak akses login dengan batas maksimal 3 kali percobaan password yang salah sebelum aplikasi tertutup otomatis.
- **Cetak Struk & Laporan Keuangan:** Menampilkan struk transaksi serta rekap laporan keuangan harian, bulanan, dan tahunan.

---

## Arsitektur & Penerapan PBO

### 4 Pilar Pemrograman Berorientasi Objek

| Pilar PBO | Implementasi pada Kode |
| --- | --- |
| **Encapsulation** | Atribut pada kelas `model` dideklarasikan `private`/`protected` dan diakses melalui *getter/setter*; kredensial disimpan dalam bentuk *hash* melalui `PasswordUtil`. |
| **Inheritance** | `CuciReguler`, `CuciHydraulic`, dan `NanoCoating` mewarisi `PaketCuci`; `Pemasukan` dan `Pengeluaran` mewarisi `ArusKas`; lima panel GUI mewarisi `PanelData`. |
| **Polymorphism** | Metode `hitungHarga()` dan `hitungDurasi()` diimplementasikan spesifik per jenis paket; `LaporanKeuangan` mengakumulasi `getNilaiBersih()` pada `ArusKas` secara polimorfik. |
| **Abstraction** | `PaketCuci`, `ArusKas`, dan `PanelData` dirancang sebagai kelas abstrak (`abstract class`) untuk menyeragamkan kontrak perilaku dan struktur. |

### Operasi CRUD (`JDBC` & `PreparedStatement`)

| Operasi | Cakupan pada Aplikasi |
| --- | --- |
| **Create** | Menambah data antrean, paket layanan, *washer*, dan catatan keuangan melalui form GUI. |
| **Read** | Menampilkan data pada `JTable`, mencari riwayat pelanggan (nama, plat, no. HP), serta memfilter laporan berdasarkan periode. |
| **Update** | Mengubah data paket, *washer*, atau catatan keuangan, serta memperbarui status proses antrean (*mulai cuci* dan *selesai*). |
| **Delete** | Menghapus data antrean, paket, *washer*, atau catatan pengeluaran langsung dari antarmuka GUI. |

---

## Prasyarat Sistem

- **Java Development Kit (JDK):** Versi **17 atau lebih baru** (file `.jar` dikompilasi untuk Java 17).
- **Database Server:** **MySQL 8** atau **MariaDB 10.4+** (contoh: XAMPP), berjalan pada port `3306` secara *default*.
- **JDBC Driver:** **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`) yang ditempatkan di direktori `release/lib/` (lihat panduan di `release/lib/README.txt`).

---

## Panduan Instalasi & Menjalankan

### 1. Persiapan Database
1. Jalankan layanan **MySQL** (misalnya melalui XAMPP).
2. Buka **phpMyAdmin**, pilih tab **Import**, arahkan ke file `database/db_carwash.sql`, lalu klik **Import**.
   - Skrip ini akan membuat ulang database `db_carwash` beserta struktur tabel dan data awal (paket, *washer*, akun pengguna, serta contoh transaksi dan keuangan).
   - Jika sudah memiliki data lama dan hanya perlu menambahkan tabel login/keuangan, impor `database/migrasi_login_keuangan.sql`.

### 2. Persiapan Driver JDBC
- Unduh **MySQL Connector/J** lalu salin berkas `.jar`-nya ke dalam folder `release/lib/`.

### 3. Menjalankan Aplikasi (File `.jar`)
Masuk ke folder `release` lalu jalankan perintah berikut:

```bash
cd release
java -jar CleanRideWash.jar
