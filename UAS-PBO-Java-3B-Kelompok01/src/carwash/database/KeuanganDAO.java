package carwash.database;

import carwash.model.ArusKas;
import carwash.model.Transaksi;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pemasukan diambil otomatis dari transaksi cuci yang sudah Selesai,
 * ditambah catatan manual (pemasukan lain & pengeluaran) di tabel arus_kas.
 */
public class KeuanganDAO {

    public List<ArusKas> ambil(LocalDate dari, LocalDate sampai) throws SQLException {
        List<ArusKas> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection()) {
            // 1. pemasukan otomatis dari transaksi cuci yang sudah selesai
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT t.id_transaksi, DATE(COALESCE(t.waktu_selesai, t.waktu_masuk)) AS tgl, "
                  + "       t.waktu_masuk, t.no_antrean, t.plat_nomor, pk.nama, t.total "
                  + "FROM transaksi t JOIN paket_cuci pk ON t.id_paket = pk.id_paket "
                  + "WHERE t.status = 'Selesai' "
                  + "AND DATE(COALESCE(t.waktu_selesai, t.waktu_masuk)) BETWEEN ? AND ?")) {
                ps.setDate(1, Date.valueOf(dari));
                ps.setDate(2, Date.valueOf(sampai));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String kode = Transaksi.kode(rs.getTimestamp("waktu_masuk").toLocalDateTime(),
                                                     rs.getInt("no_antrean"));
                        hasil.add(ArusKas.buat("PEMASUKAN", rs.getInt("id_transaksi"),
                                rs.getDate("tgl").toLocalDate(), "Jasa Cuci",
                                kode + "  " + rs.getString("plat_nomor") + "  " + rs.getString("nama"),
                                rs.getDouble("total"), true));
                    }
                }
            }
            // 2. catatan manual (pemasukan lain & pengeluaran)
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id_kas, tanggal, jenis, kategori, keterangan, jumlah FROM arus_kas "
                  + "WHERE tanggal BETWEEN ? AND ?")) {
                ps.setDate(1, Date.valueOf(dari));
                ps.setDate(2, Date.valueOf(sampai));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(ArusKas.buat(rs.getString("jenis"), rs.getInt("id_kas"),
                                rs.getDate("tanggal").toLocalDate(), rs.getString("kategori"),
                                rs.getString("keterangan"), rs.getDouble("jumlah"), false));
                    }
                }
            }
        }
        return hasil;
    }

    public void tambah(ArusKas a, int idPengguna) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO arus_kas (tanggal, jenis, kategori, keterangan, jumlah, id_pengguna) "
                   + "VALUES (?, ?, ?, ?, ?, ?)")) {
            isi(ps, a);
            ps.setInt(6, idPengguna);
            ps.executeUpdate();
        }
    }

    public void ubah(ArusKas a) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE arus_kas SET tanggal = ?, jenis = ?, kategori = ?, keterangan = ?, jumlah = ? "
                   + "WHERE id_kas = ?")) {
            isi(ps, a);
            ps.setInt(6, a.getId());
            if (ps.executeUpdate() == 0) throw new SQLException("Catatan tidak ditemukan.");
        }
    }

    public void hapus(int idKas) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM arus_kas WHERE id_kas = ?")) {
            ps.setInt(1, idKas);
            ps.executeUpdate();
        }
    }

    private void isi(PreparedStatement ps, ArusKas a) throws SQLException {
        ps.setDate(1, Date.valueOf(a.getTanggal()));
        ps.setString(2, a.getJenis());
        ps.setString(3, a.getKategori());
        ps.setString(4, a.getKeterangan());
        ps.setDouble(5, a.getJumlah());
    }
}
