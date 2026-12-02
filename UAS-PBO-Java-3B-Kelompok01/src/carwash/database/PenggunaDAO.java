package carwash.database;

import carwash.logic.PasswordUtil;
import carwash.model.Pengguna;

import java.sql.*;

public class PenggunaDAO {
    /** @return pengguna jika username & password cocok, null jika salah. */
    public Pengguna login(String username, String password) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, salt, nama_lengkap, role "
                   + "FROM pengguna WHERE username = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                if (!PasswordUtil.cocok(password, rs.getString("salt"), rs.getString("password_hash"))) return null;
                return new Pengguna(rs.getInt("id_pengguna"), rs.getString("username"),
                        rs.getString("nama_lengkap"), Pengguna.Role.valueOf(rs.getString("role")));
            }
        }
    }

    public void gantiPassword(int idPengguna, String passwordBaru) throws SQLException {
        String salt = PasswordUtil.buatSalt();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE pengguna SET password_hash = ?, salt = ? WHERE id_pengguna = ?")) {
            ps.setString(1, PasswordUtil.hash(salt, passwordBaru));
            ps.setString(2, salt);
            ps.setInt(3, idPengguna);
            ps.executeUpdate();
        }
    }
}
