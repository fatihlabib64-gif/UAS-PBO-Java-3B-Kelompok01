-- Tambahan untuk database db_carwash yang SUDAH ADA (data lama tidak dihapus).
-- Pakai file ini kalau tidak ingin import ulang schema.sql.
USE db_carwash;

CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna   INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,
    salt          VARCHAR(32)  NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN', 'KASIR') NOT NULL DEFAULT 'KASIR'
);

INSERT IGNORE INTO pengguna (username, salt, password_hash, nama_lengkap, role) VALUES
('admin', 'a1b2c3d4e5f60718', SHA2(CONCAT('a1b2c3d4e5f60718', 'admin123'), 256), 'Administrator', 'ADMIN'),
('kasir', '9f8e7d6c5b4a3210', SHA2(CONCAT('9f8e7d6c5b4a3210', 'kasir123'), 256), 'Kasir Depan',   'KASIR');

CREATE TABLE IF NOT EXISTS arus_kas (
    id_kas      INT AUTO_INCREMENT PRIMARY KEY,
    tanggal     DATE NOT NULL,
    jenis       ENUM('PEMASUKAN', 'PENGELUARAN') NOT NULL,
    kategori    VARCHAR(50)  NOT NULL,
    keterangan  VARCHAR(200),
    jumlah      DOUBLE NOT NULL CHECK (jumlah > 0),
    id_pengguna INT NULL,
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL
);
