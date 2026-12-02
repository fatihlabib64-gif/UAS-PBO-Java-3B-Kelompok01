package carwash.model;

public class Kendaraan {
    private String platNomor;
    private String merk;
    private UkuranKendaraan ukuran;
    private Pelanggan pemilik;

    public Kendaraan(String platNomor, String merk, UkuranKendaraan ukuran) {
        this(platNomor, merk, ukuran, null);
    }

    public Kendaraan(String platNomor, String merk, UkuranKendaraan ukuran, Pelanggan pemilik) {
        this.platNomor = platNomor;
        this.merk = merk;
        this.ukuran = ukuran;
        this.pemilik = pemilik;
    }

    public String getPlatNomor() { return platNomor; }
    public String getMerk() { return merk; }
    public UkuranKendaraan getUkuran() { return ukuran; }
    public Pelanggan getPemilik() { return pemilik; }
}
