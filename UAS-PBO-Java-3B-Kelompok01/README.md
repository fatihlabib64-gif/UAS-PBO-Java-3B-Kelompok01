# CleanRideWash — Sistem Manajemen Car Wash & Auto Detailing

UAS Pemrograman Berorientasi Objek (SYS61516) — S1 Sistem Informasi, Fakultas Ilmu Komputer, Universitas Singaperbangsa Karawang
Semester Gasal TA 2026/2027 · Dosen: Taufik Ridwan

## Identitas Kelompok

| Nama | NIM |
| --- | --- |
| Muhammad Fatih Labib | 2510631250071 |
| Asfa Zikry Al Fathir | 2510631250026 |

Kelas: **3B** · Kelompok: **01**

## Tema yang Dipilih

**Tema 10 — Sistem Manajemen Car Wash & Auto Detailing**

## Deskripsi Singkat Aplikasi

CleanRideWash adalah aplikasi desktop (Java Swing + MySQL/MariaDB via JDBC) untuk mengelola usaha cuci mobil: antrean otomatis dengan estimasi selesai, paket layanan (Reguler, Hydraulic, Nano Coating), penugasan washer sesuai spesialisasi, riwayat pelanggan, login berperan (ADMIN / KASIR), cetak struk, dan laporan keuangan harian/bulanan/tahunan.

**Penerapan 4 pilar PBO**

| Pilar | Contoh pada kode |
| --- | --- |
| Encapsulation | Atribut kelas `model` bersifat `private`/`protected`, diakses lewat getter; password disimpan sebagai hash (`PasswordUtil`) |
| Inheritance | `CuciReguler`, `CuciHydraulic`, `NanoCoating` extends `PaketCuci`; `Pemasukan`, `Pengeluaran` extends `ArusKas`; 5 panel GUI extends `PanelData` |
| Polymorphism | `hitungHarga()` / `hitungDurasi()` pada tiap jenis paket; `getNilaiBersih()` pada `ArusKas` dijumlahkan `LaporanKeuangan` tanpa memeriksa jenisnya |
| Abstraction | `PaketCuci`, `ArusKas`, dan `PanelData` adalah kelas abstrak |

**Operasi CRUD (JDBC, `PreparedStatement`)**

| Operasi | Contoh |
| --- | --- |
| Create | Tambah antrean, paket, washer, catatan keuangan dari form GUI |
| Read | Data tampil di `JTable`; pencarian riwayat (nama / plat / no. HP) dan filter periode laporan |
| Update | Ubah paket, washer, catatan keuangan; mulai cuci dan selesai pada antrean |
| Delete | Hapus antrean, paket, washer, catatan pengeluaran lewat tombol di GUI |

## Kebutuhan Sistem

- **JDK 17 atau lebih baru** (jar dikompilasi untuk Java 17)
- **DBMS: MySQL 8 / MariaDB 10.4+** (mis. dari XAMPP), port 3306
- **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`) — letakkan di `release/lib/` (lihat `release/lib/README.txt`)

## Langkah Menjalankan Program

1. **Siapkan database.** Nyalakan MySQL (XAMPP), buka phpMyAdmin → tab *Import* → pilih `database/db_carwash.sql` → *Import*.
   Skrip ini membuat ulang database `db_carwash` beserta struktur tabel dan data awal (paket, washer, akun, contoh transaksi & keuangan).
   Bila sudah punya data lama dan hanya perlu tabel login/keuangan, import `database/migrasi_login_keuangan.sql`.
2. **Siapkan driver.** Unduh MySQL Connector/J dan salin file `.jar`-nya ke folder `release/lib/`.
3. **Jalankan aplikasi.**
   ```bash
   cd release
   java -jar CleanRideWash.jar
   ```
   Bila MySQL memakai port selain 3306: `java -Dcarwash.db.port=3307 -jar CleanRideWash.jar`
4. **Login** dengan akun awal:

   | Username | Password | Peran | Akses |
   | --- | --- | --- | --- |
   | admin | admin123 | ADMIN | Semua menu |
   | kasir | kasir123 | KASIR | Antrean Cuci & Riwayat Pelanggan |

   Salah password 3 kali, aplikasi ditutup.

**Menjalankan dari source code (NetBeans / VS Code / terminal)**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp "out:release/lib/*" carwash.Main        # Windows: ganti ":" dengan ";"
```

`carwash.DemoKonsol` adalah demo konsol (ArrayList, HashMap, LinkedHashMap, HashSet) yang tidak memerlukan database.

## Struktur Repositori

```
README.md
src/carwash/        kode sumber (package: model, logic, database, gui, ui)
database/           db_carwash.sql (struktur + data awal), migrasi_login_keuangan.sql
docs/               laporan akhir (.pdf dan .docx) + gambar Class Diagram dan Diagram Package
release/            CleanRideWash.jar + lib/ (MySQL Connector/J)
```

## Dokumen

- Laporan akhir: `docs/Laporan_Akhir_UAS_CleanRideWash.pdf` (UML, implementasi, Black-Box Testing CRUD)
- Class Diagram (resolusi tinggi): `docs/class_diagram_model_logic.png` (package model dan logic), `docs/class_diagram_database.png` (package database), `docs/class_diagram_gui.png` (package gui dan ui); `docs/class_diagram_laporan.png` adalah diagram ringkas di laporan
- Diagram Package: `docs/diagram_package.png`
