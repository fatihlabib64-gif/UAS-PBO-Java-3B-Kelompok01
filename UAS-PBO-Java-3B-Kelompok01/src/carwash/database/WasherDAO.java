package carwash.database;

import carwash.model.*;
import carwash.logic.AntreanManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WasherDAO {
    public List<Washer> ambilSemua() throws SQLException {
        List<Washer> hasil = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id_washer, nama, spesialisasi, no_hp, status FROM washer ORDER BY nama")) {
            while (rs.next()) {
                hasil.add(new Washer(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
            }
        }
        return hasil;
    }

    public void tambah(Washer w) throws SQLException {
        jalankan("INSERT INTO washer (nama, spesialisasi, no_hp, status) VALUES (?, ?, ?, ?)", w, false);
    }

    public void ubah(Washer w) throws SQLException {
        jalankan("UPDATE washer SET nama = ?, spesialisasi = ?, no_hp = ?, status = ? WHERE id_washer = ?", w, true);
    }

    private void jalankan(String sql, Washer w, boolean pakaiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, w.getNama());
            ps.setString(2, w.getSpesialisasi());
            ps.setString(3, w.getNoHp());
            ps.setString(4, w.getStatus());
            if (pakaiId) ps.setInt(5, w.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Washer dengan nama '" + w.getNama() + "' sudah ada.");
        }
    }

    public void hapus(int idWasher) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM washer WHERE id_washer = ?")) {
            ps.setInt(1, idWasher);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Washer sudah punya riwayat cucian, jadi tidak bisa dihapus.\n"
                    + "Ubah statusnya menjadi LIBUR saja.");
        }
    }
}
