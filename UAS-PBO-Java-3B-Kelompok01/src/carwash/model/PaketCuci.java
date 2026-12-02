package carwash.model;

public abstract class PaketCuci {
    protected int id;
    protected String kode, nama, material, deskripsi;
    protected double hargaDasar;
    protected int durasiDasar; // menit

    public PaketCuci(int id, String kode, String nama, double hargaDasar, int durasiDasar,
                     String material, String deskripsi) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.hargaDasar = hargaDasar;
        this.durasiDasar = durasiDasar;
        this.material = material;
        this.deskripsi = deskripsi;
    }

    public abstract String getJenis();
    public abstract double hitungHarga(UkuranKendaraan ukuran);
    public abstract int hitungDurasi(UkuranKendaraan ukuran);

    public static PaketCuci buat(String jenis, int id, String kode, String nama, double harga, int durasi,
                                 String material, String deskripsi) {
        switch (jenis) {
            case "HYDRAULIC":    return new CuciHydraulic(id, kode, nama, harga, durasi, material, deskripsi);
            case "NANO_COATING": return new NanoCoating(id, kode, nama, harga, durasi, material, deskripsi);
            default:             return new CuciReguler(id, kode, nama, harga, durasi, material, deskripsi);
        }
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getMaterial() { return material; }
    public String getDeskripsi() { return deskripsi; }
    public double getHargaDasar() { return hargaDasar; }
    public int getDurasiDasar() { return durasiDasar; }

    @Override
    public String toString() { return kode + "  -  " + nama; }
}
