package carwash.database;

import carwash.model.*;
import carwash.logic.AntreanManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaketDAO {
    public List<PaketCuci> ambilSemua() throws SQLException {
        List<PaketCuci> hasil = new ArrayList<>();
        String sql = "SELECT id_paket, kode, jenis, nama, harga_dasar, durasi_dasar, material, deskripsi "
                   + "FROM paket_cuci ORDER BY jenis, harga_dasar";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(PaketCuci.buat(rs.getString("jenis"), rs.getInt("id_paket"), rs.getString("kode"),
                        rs.getString("nama"), rs.getDouble("harga_dasar"), rs.getInt("durasi_dasar"),
                        rs.getString("material"), rs.getString("deskripsi")));
            }
        }
        return hasil;
    }

    public void tambah(PaketCuci p) throws SQLException {
        jalankan("INSERT INTO paket_cuci (kode, jenis, nama, durasi_dasar, harga_dasar, material, deskripsi) "
               + "VALUES (?, ?, ?, ?, ?, ?, ?)", p, false);
    }

    public void ubah(PaketCuci p) throws SQLException {
        jalankan("UPDATE paket_cuci SET kode = ?, jenis = ?, nama = ?, durasi_dasar = ?, harga_dasar = ?, "
               + "material = ?, deskripsi = ? WHERE id_paket = ?", p, true);
    }

    private void jalankan(String sql, PaketCuci p, boolean pakaiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getJenis());
            ps.setString(3, p.getNama());
            ps.setInt(4, p.getDurasiDasar());
            ps.setDouble(5, p.getHargaDasar());
            ps.setString(6, p.getMaterial());
            ps.setString(7, p.getDeskripsi());
            if (pakaiId) ps.setInt(8, p.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Kode paket '" + p.getKode() + "' sudah dipakai paket lain.");
        }
    }

    public void hapus(int idPaket) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM paket_cuci WHERE id_paket = ?")) {
            ps.setInt(1, idPaket);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Paket sudah dipakai pada transaksi, jadi tidak bisa dihapus.");
        }
    }
}
