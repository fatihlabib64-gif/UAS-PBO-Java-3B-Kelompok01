package carwash.model;

/** Akun yang bisa login ke aplikasi. ADMIN mengakses semua menu, KASIR hanya antrean & riwayat. */
public class Pengguna {
    public enum Role { ADMIN, KASIR }

    private final int id;
    private final String username;
    private final String namaLengkap;
    private final Role role;

    public Pengguna(int id, String username, String namaLengkap, Role role) {
        this.id = id;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public boolean isAdmin() { return role == Role.ADMIN; }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap; }
    public Role getRole() { return role; }
}
