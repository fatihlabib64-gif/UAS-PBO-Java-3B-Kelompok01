<p align="center">
  <img src="assets/banner.svg" alt="CleanRideWash — Sistem Manajemen Car Wash & Auto Detailing" width="100%"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17+"/>
  <img src="https://img.shields.io/badge/UI-Java%20Swing-2563EB?style=for-the-badge" alt="Java Swing"/>
  <img src="https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-00758F?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
  <img src="https://img.shields.io/badge/Course-SYS61516%20(PBO)-0F766E?style=for-the-badge" alt="SYS61516"/>
</p>

> **UAS Pemrograman Berorientasi Objek (`SYS61516`)**  
> Program Studi S1 Sistem Informasi · Fakultas Ilmu Komputer · Universitas Singaperbangsa Karawang (UNSIKA)  
> Semester Gasal TA 2026/2027 · Dosen Pengampu: **Bapak Taufik Ridwan**

---

## Identitas Kelompok

| Nama | NIM | Kelas | Kelompok |
| --- | --- | --- | --- |
| **Muhammad Fatih Labib** | `2510631250071` | 3B | 01 |
| **Asfa Zikry Al Fathir** | `2510631250026` | 3B | 01 |

---

## Deskripsi Singkat Aplikasi

**CleanRideWash** adalah aplikasi desktop (**Java Swing + MySQL/MariaDB via JDBC**) untuk mengelola operasional harian usaha *car wash* dan *auto detailing*:

- **Antrean Otomatis & Estimasi Selesai:** Mengatur antrean kendaraan, estimasi durasi selesai, dan status pengerjaan.
- **Paket Layanan:** Mendukung layanan *Reguler*, *Hydraulic*, dan *Nano Coating*.
- **Penugasan Washer:** Menyesuaikan *washer* dengan spesialisasi dan ketersediaan.
- **Riwayat Pelanggan:** Pencatatan transaksi dan pencarian cepat berdasarkan nama, plat nomor, atau nomor HP.
- **Autentikasi Berperan (`ADMIN` / `KASIR`):** Pembatasan akses menu; salah password **3 kali** akan menutup aplikasi.
- **Cetak Struk & Laporan Keuangan:** Menampilkan struk transaksi serta rekap keuangan harian, bulanan, dan tahunan.

---

## Penerapan 4 Pilar PBO

| Pilar | Contoh pada Kode |
| --- | --- |
| **Encapsulation** | Atribut kelas `model` bersifat `private`/`protected` dan diakses lewat *getter*; password disimpan sebagai *hash* (`PasswordUtil`). |
| **Inheritance** | `CuciReguler`, `CuciHydraulic`, `NanoCoating` extends `PaketCuci`; `Pemasukan`, `Pengeluaran` extends `ArusKas`; 5 panel GUI extends `PanelData`. |
| **Polymorphism** | `hitungHarga()` / `hitungDurasi()` pada tiap jenis paket; `getNilaiBersih()` pada `ArusKas` dijumlahkan `LaporanKeuangan` tanpa memeriksa jenisnya. |
| **Abstraction** | `PaketCuci`, `ArusKas`, dan `PanelData` adalah kelas abstrak. |

## Operasi CRUD (`JDBC`, `PreparedStatement`)

| Operasi | Contoh |
| --- | --- |
| **Create** | Tambah antrean, paket, *washer*, catatan keuangan dari form GUI. |
| **Read** | Data tampil di `JTable`; pencarian riwayat (nama / plat / no. HP) dan filter periode laporan. |
| **Update** | Ubah paket, *washer*, catatan keuangan; mulai cuci dan selesai pada antrean. |
| **Delete** | Hapus antrean, paket, *washer*, catatan pengeluaran lewat tombol di GUI. |

---

## Kebutuhan Sistem

- **JDK 17 atau lebih baru** (`.jar` dikompilasi untuk Java 17)
- **DBMS:** **MySQL 8 / MariaDB 10.4+** (mis. dari XAMPP), port `3306`
- **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`) — letakkan di `release/lib/` (lihat `release/lib/README.txt`)

---

## Langkah Menjalankan Program

1. **Siapkan database.** Nyalakan MySQL (XAMPP), buka phpMyAdmin → tab **Import** → pilih `database/db_carwash.sql` → **Import**.  
   Skrip ini membuat ulang database `db_carwash` beserta struktur tabel dan data awal (paket, *washer*, akun, contoh transaksi & keuangan).  
   Bila sudah punya data lama dan hanya perlu tabel login/keuangan, import `database/migrasi_login_keuangan.sql`.
2. **Siapkan driver.** Unduh MySQL Connector/J dan salin file `.jar`-nya ke folder `release/lib/`.
3. **Jalankan aplikasi.**
   ```bash
   cd release
   java -jar CleanRideWash.jar
