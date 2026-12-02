package carwash.model;

import java.util.ArrayList;
import java.util.List;

public class Pelanggan {
    private int id;
    private String nama;
    private String noHp;
    private List<Transaksi> riwayat = new ArrayList<>();

    public Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
    }

    public void tambahRiwayat(Transaksi t) { riwayat.add(t); }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public List<Transaksi> getRiwayat() { return riwayat; }
}
