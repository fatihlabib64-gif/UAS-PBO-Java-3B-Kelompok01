-- Basis data CleanRideWash - Sistem Manajemen Pencucian Mobil
-- Jalankan di phpMyAdmin (tab Import) atau: mysql -u root < schema.sql
-- PERHATIAN: skrip ini menghapus db_carwash lama lalu membuatnya ulang.

DROP DATABASE IF EXISTS db_carwash;
CREATE DATABASE db_carwash;
USE db_carwash;

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    no_hp        VARCHAR(20)
);

CREATE TABLE kendaraan (
    plat_nomor   VARCHAR(15) PRIMARY KEY,
    merk         VARCHAR(50),
    ukuran       ENUM('KECIL', 'SEDANG', 'BESAR') NOT NULL,
    id_pelanggan INT,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
);

CREATE TABLE paket_cuci (
    id_paket     INT AUTO_INCREMENT PRIMARY KEY,
    kode         VARCHAR(10) NOT NULL UNIQUE,
    jenis        ENUM('REGULER', 'HYDRAULIC', 'NANO_COATING') NOT NULL,
    nama         VARCHAR(60) NOT NULL,
    durasi_dasar INT NOT NULL,              -- menit, untuk mobil kecil
    harga_dasar  DOUBLE NOT NULL,           -- rupiah, untuk mobil kecil
    material     VARCHAR(100),
    deskripsi    VARCHAR(200)
);

CREATE TABLE washer (
    id_washer    INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(50) NOT NULL UNIQUE,
    spesialisasi ENUM('CUCI', 'DETAILER') NOT NULL,
    no_hp        VARCHAR(20),
    status       ENUM('TERSEDIA', 'BERTUGAS', 'LIBUR') DEFAULT 'TERSEDIA'
);

CREATE TABLE transaksi (
    id_transaksi     INT AUTO_INCREMENT PRIMARY KEY,
    no_antrean       INT NOT NULL,
    id_pelanggan     INT NOT NULL,
    plat_nomor       VARCHAR(15) NOT NULL,
    id_paket         INT NOT NULL,
    id_washer        INT NULL,
    waktu_masuk      DATETIME NOT NULL,
    waktu_mulai      DATETIME NULL,          -- jam mobil mulai dicuci
    estimasi_selesai DATETIME NOT NULL,
    waktu_selesai    DATETIME NULL,          -- jam selesai sebenarnya
    total            DOUBLE NOT NULL,
    status           ENUM('Menunggu', 'Dicuci', 'Selesai') DEFAULT 'Menunggu',
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    FOREIGN KEY (plat_nomor)   REFERENCES kendaraan(plat_nomor),
    FOREIGN KEY (id_paket)     REFERENCES paket_cuci(id_paket),
    FOREIGN KEY (id_washer)    REFERENCES washer(id_washer)
);

INSERT INTO paket_cuci (kode, jenis, nama, durasi_dasar, harga_dasar, material, deskripsi) VALUES
('REG-01', 'REGULER',      'Cuci Reguler Basic',     30,  40000,   'Shampoo pH netral, lap microfiber',     'Cuci body luar dan pengeringan'),
('REG-02', 'REGULER',      'Cuci Reguler + Wax',     45,  60000,   'Shampoo + wax spray + tire dressing',   'Cuci body, wax, semir ban'),
('HYD-01', 'HYDRAULIC',    'Hydraulic Snow Foam',    60,  90000,   'Hydraulic lift, snow foam, air bertekanan', 'Cuci body dan kolong mobil'),
('HYD-02', 'HYDRAULIC',    'Hydraulic + Engine',     90,  150000,  'Hydraulic lift, degreaser, engine cleaner', 'Cuci kolong dan ruang mesin'),
('NAN-01', 'NANO_COATING', 'Nano Ceramic 1 Layer',   240, 750000,  'Nano ceramic coating 9H (1 layer)',     'Coating 1 lapis, tahan 6 bulan'),
('NAN-02', 'NANO_COATING', 'Nano Ceramic 3 Layer',   480, 1800000, 'Nano ceramic 9H (3 layer) + compound polish', 'Poles + coating 3 lapis, tahan 2 tahun');

INSERT INTO washer (nama, spesialisasi, no_hp) VALUES
('Budi Santoso',  'CUCI',     '081200000001'),
('Andi Pratama',  'CUCI',     '081200000002'),
('Eko Wijaya',    'CUCI',     '081200000003'),
('Rizky Ramadhan','DETAILER', '081200000004'),
('Dimas Saputra', 'DETAILER', '081200000005');

-- ===================== LOGIN =====================
-- Password disimpan sebagai SHA-256(salt + password), bukan teks asli.
CREATE TABLE pengguna (
    id_pengguna   INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,
    salt          VARCHAR(32)  NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN', 'KASIR') NOT NULL DEFAULT 'KASIR'
);

-- akun awal:  admin / admin123   dan   kasir / kasir123
INSERT INTO pengguna (username, salt, password_hash, nama_lengkap, role) VALUES
('admin', 'a1b2c3d4e5f60718', SHA2(CONCAT('a1b2c3d4e5f60718', 'admin123'), 256), 'Administrator', 'ADMIN'),
('kasir', '9f8e7d6c5b4a3210', SHA2(CONCAT('9f8e7d6c5b4a3210', 'kasir123'), 256), 'Kasir Depan',   'KASIR');

-- ===================== KEUANGAN =====================
-- Pemasukan jasa cuci diambil otomatis dari tabel transaksi (status Selesai).
-- Tabel ini untuk catatan manual: pengeluaran operasional & pemasukan lain.
CREATE TABLE arus_kas (
    id_kas      INT AUTO_INCREMENT PRIMARY KEY,
    tanggal     DATE NOT NULL,
    jenis       ENUM('PEMASUKAN', 'PENGELUARAN') NOT NULL,
    kategori    VARCHAR(50)  NOT NULL,
    keterangan  VARCHAR(200),
    jumlah      DOUBLE NOT NULL CHECK (jumlah > 0),
    id_pengguna INT NULL,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL
);

-- ===================== DATA CONTOH (untuk demo laporan) =====================
INSERT INTO pelanggan (nama, no_hp) VALUES
('Rizal Hakim',   '08123456789'),
('Bagas Pratama', '08571234567'),
('Siti Aminah',   '08129876543'),
('Dewi Lestari',  '08561112233');

INSERT INTO kendaraan (plat_nomor, merk, ukuran, id_pelanggan) VALUES
('T 1234 AB', 'Honda Brio',      'KECIL',  1),
('T 5678 CD', 'Toyota Fortuner', 'BESAR',  2),
('B 2468 EF', 'Toyota Avanza',   'SEDANG', 3),
('D 1357 GH', 'Honda Civic',     'SEDANG', 4);

-- transaksi selesai pada beberapa tanggal (relatif terhadap hari ini)
INSERT INTO transaksi (no_antrean, id_pelanggan, plat_nomor, id_paket, id_washer,
                       waktu_masuk, waktu_mulai, estimasi_selesai, waktu_selesai, total, status) VALUES
(1, 1, 'T 1234 AB', 1, 1, TIMESTAMP(CURDATE(), '08:00'), TIMESTAMP(CURDATE(), '08:05'),
    TIMESTAMP(CURDATE(), '08:35'), TIMESTAMP(CURDATE(), '08:33'), 40000, 'Selesai'),
(1, 3, 'B 2468 EF', 3, 2, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '09:00'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '09:10'),
    TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:25'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:20'), 126000, 'Selesai'),
(2, 2, 'T 5678 CD', 5, 4, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '09:30'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '09:40'),
    TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '16:40'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '16:50'), 1225000, 'Selesai'),
(1, 4, 'D 1357 GH', 2, 3, TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '10:00'), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '10:05'),
    TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '11:00'), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '10:58'), 72000, 'Selesai'),
(1, 1, 'T 1234 AB', 4, 1, TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '13:00'), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '13:05'),
    TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '14:50'), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '14:45'), 165000, 'Selesai'),
(1, 3, 'B 2468 EF', 2, 2, TIMESTAMP(CURDATE() - INTERVAL 75 DAY, '08:30'), TIMESTAMP(CURDATE() - INTERVAL 75 DAY, '08:30'),
    TIMESTAMP(CURDATE() - INTERVAL 75 DAY, '09:26'), TIMESTAMP(CURDATE() - INTERVAL 75 DAY, '09:30'), 72000, 'Selesai');

INSERT INTO arus_kas (tanggal, jenis, kategori, keterangan, jumlah, id_pengguna) VALUES
(CURDATE(),                     'PENGELUARAN', 'Bahan Cuci',      'Shampoo pH netral 5 liter',  85000, 1),
(CURDATE() - INTERVAL 2 DAY,    'PENGELUARAN', 'Bahan Cuci',      'Cairan nano ceramic 9H',    350000, 1),
(CURDATE() - INTERVAL 2 DAY,    'PEMASUKAN',   'Penjualan Produk','Parfum mobil 2 pcs',         50000, 1),
(CURDATE() - INTERVAL 5 DAY,    'PENGELUARAN', 'Listrik & Air',   'Token listrik',             200000, 1),
(CURDATE() - INTERVAL 30 DAY,   'PENGELUARAN', 'Gaji Washer',     'Gaji 5 washer',            7500000, 1),
(CURDATE() - INTERVAL 40 DAY,   'PENGELUARAN', 'Perawatan Mesin', 'Servis jet cleaner',        300000, 1),
(CURDATE() - INTERVAL 75 DAY,   'PENGELUARAN', 'Peralatan',       'Lap microfiber 20 pcs',     150000, 1);
