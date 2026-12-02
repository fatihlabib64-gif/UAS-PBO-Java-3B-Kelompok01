package carwash.database;

import carwash.model.*;
import carwash.logic.AntreanManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {
    public int simpan(String nama, String noHp, String plat, String merk,
                      UkuranKendaraan ukuran, PaketCuci paket) throws SQLException {
        LocalDateTime masuk = LocalDateTime.now();
        LocalDateTime selesai = masuk.plusMinutes(paket.hitungDurasi(ukuran));

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idPelanggan = cariAtauBuatPelanggan(c, nama, noHp);

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO kendaraan (plat_nomor, merk, ukuran, id_pelanggan) VALUES (?, ?, ?, ?) "
                      + "ON DUPLICATE KEY UPDATE merk = VALUES(merk), ukuran = VALUES(ukuran), "
                      + "id_pelanggan = VALUES(id_pelanggan)")) {
                    ps.setString(1, plat);
                    ps.setString(2, merk);
                    ps.setString(3, ukuran.name());
                    ps.setInt(4, idPelanggan);
                    ps.executeUpdate();
                }

                int noAntrean;
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery(
                        "SELECT COALESCE(MAX(no_antrean), 0) + 1 FROM transaksi WHERE DATE(waktu_masuk) = CURDATE()")) {
                    rs.next();
                    noAntrean = rs.getInt(1);
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO transaksi (no_antrean, id_pelanggan, plat_nomor, id_paket, "
                      + "waktu_masuk, estimasi_selesai, total) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setInt(1, noAntrean);
                    ps.setInt(2, idPelanggan);
                    ps.setString(3, plat);
                    ps.setInt(4, paket.getId());
                    ps.setTimestamp(5, Timestamp.valueOf(masuk));
                    ps.setTimestamp(6, Timestamp.valueOf(selesai));
                    ps.setDouble(7, paket.hitungHarga(ukuran));
                    ps.executeUpdate();
                }

                c.commit();
                return noAntrean;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private int cariAtauBuatPelanggan(Connection c, String nama, String noHp) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_pelanggan FROM pelanggan WHERE nama = ? AND no_hp = ? LIMIT 1")) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pelanggan (nama, no_hp) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static final String SELECT_TRANSAKSI =
          "SELECT t.id_transaksi, t.no_antrean, p.id_pelanggan, p.nama, p.no_hp, "
        + "       k.plat_nomor, k.merk, k.ukuran, pk.kode, w.id_washer, w.nama, "
        + "       t.waktu_masuk, t.estimasi_selesai, t.total, t.status, t.waktu_mulai, t.waktu_selesai "
        + "FROM transaksi t "
        + "JOIN pelanggan p   ON t.id_pelanggan = p.id_pelanggan "
        + "JOIN kendaraan k   ON t.plat_nomor   = k.plat_nomor "
        + "JOIN paket_cuci pk ON t.id_paket     = pk.id_paket "
        + "LEFT JOIN washer w ON t.id_washer    = w.id_washer ";

    public List<Transaksi> ambilAntreanHariIni(AntreanManager katalog) throws SQLException {
        return bacaTransaksi(SELECT_TRANSAKSI + "WHERE DATE(t.waktu_masuk) = CURDATE() ORDER BY t.no_antrean",
                             katalog);
    }

    public List<Transaksi> ambilRiwayat(String kataKunci, AntreanManager katalog) throws SQLException {
        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        return bacaTransaksi(SELECT_TRANSAKSI
                + "WHERE p.nama LIKE ? OR t.plat_nomor LIKE ? OR p.no_hp LIKE ? "
                + "ORDER BY t.waktu_masuk DESC LIMIT 500", katalog, pola, pola, pola);
    }

    private List<Transaksi> bacaTransaksi(String sql, AntreanManager katalog, String... param)
            throws SQLException {
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) ps.setString(i + 1, param[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pelanggan p = new Pelanggan(rs.getInt(3), rs.getString(4), rs.getString(5));
                    Kendaraan k = new Kendaraan(rs.getString(6), rs.getString(7),
                                                UkuranKendaraan.valueOf(rs.getString(8)), p);
                    PaketCuci paket = katalog.getPaket(rs.getString(9));
                    Washer w = rs.getString(11) == null ? null
                             : new Washer(rs.getInt(10), rs.getString(11), null, null, "BERTUGAS");
                    Timestamp mulai = rs.getTimestamp(16);
                    Timestamp selesai = rs.getTimestamp(17);
                    Transaksi tr = new Transaksi(rs.getInt(1), rs.getInt(2), p, k, paket, w,
                            rs.getTimestamp(12).toLocalDateTime(), mulai == null ? null : mulai.toLocalDateTime(),
                            rs.getTimestamp(13).toLocalDateTime(),
                            rs.getDouble(14), Transaksi.Status.dariTeks(rs.getString(15)));
                    if (selesai != null) tr.setWaktuSelesai(selesai.toLocalDateTime());
                    hasil.add(tr);
                }
            }
        }
        return hasil;
    }

    public List<Kendaraan> ambilSemuaKendaraan() throws SQLException {
        String sql = "SELECT k.plat_nomor, k.merk, k.ukuran, p.id_pelanggan, p.nama, p.no_hp "
                   + "FROM kendaraan k LEFT JOIN pelanggan p ON k.id_pelanggan = p.id_pelanggan";
        List<Kendaraan> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Pelanggan p = rs.getString(5) == null ? null
                        : new Pelanggan(rs.getInt(4), rs.getString(5), rs.getString(6));
                hasil.add(new Kendaraan(rs.getString(1), rs.getString(2),
                                        UkuranKendaraan.valueOf(rs.getString(3)), p));
            }
        }
        return hasil;
    }

    public String mulaiCuci(int idTransaksi, int durasiMenit) throws SQLException {
        LocalDateTime mulai = LocalDateTime.now();
        LocalDateTime estimasi = mulai.plusMinutes(durasiMenit);
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idWasher;
                String namaWasher;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT w.id_washer, w.nama FROM washer w, transaksi t JOIN paket_cuci pk USING (id_paket) "
                      + "WHERE t.id_transaksi = ? AND w.status = 'TERSEDIA' "
                      + "AND (w.spesialisasi = 'DETAILER' OR pk.jenis <> 'NANO_COATING') "
                      + "ORDER BY (w.spesialisasi = 'DETAILER'), w.id_washer LIMIT 1 FOR UPDATE")) {
                    ps.setInt(1, idTransaksi);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Tidak ada washer yang tersedia untuk paket ini.\n"
                                    + "Ingat: Nano Coating hanya bisa ditangani washer DETAILER.");
                        }
                        idWasher = rs.getInt(1);
                        namaWasher = rs.getString(2);
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE transaksi SET status = 'Dicuci', id_washer = ?, waktu_mulai = ?, "
                      + "estimasi_selesai = ? WHERE id_transaksi = ? AND status = 'Menunggu'")) {
                    ps.setInt(1, idWasher);
                    ps.setTimestamp(2, Timestamp.valueOf(mulai));
                    ps.setTimestamp(3, Timestamp.valueOf(estimasi));
                    ps.setInt(4, idTransaksi);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Transaksi tidak ditemukan atau sudah diproses.");
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE washer SET status = 'BERTUGAS' WHERE id_washer = ?")) {
                    ps.setInt(1, idWasher);
                    ps.executeUpdate();
                }

                c.commit();
                return namaWasher;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void tandaiSelesai(int idTransaksi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                lepasWasher(c, idTransaksi);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE transaksi SET status = 'Selesai', waktu_selesai = ? "
                      + "WHERE id_transaksi = ? AND status = 'Dicuci'")) {
                    ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                    ps.setInt(2, idTransaksi);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Transaksi belum dicuci atau sudah selesai.");
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void hapus(int idTransaksi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                lepasWasher(c, idTransaksi); // bebaskan washer dulu
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id_transaksi = ?")) {
                    ps.setInt(1, idTransaksi);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void lepasWasher(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE washer w JOIN transaksi t ON t.id_washer = w.id_washer "
              + "SET w.status = 'TERSEDIA' WHERE t.id_transaksi = ? AND t.status = 'Dicuci'")) {
            ps.setInt(1, idTransaksi);
            ps.executeUpdate();
        }
    }
}
