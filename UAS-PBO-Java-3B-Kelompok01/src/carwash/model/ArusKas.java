package carwash.model;

import java.time.LocalDate;

/**
 * Satu catatan uang masuk / keluar. Kelas abstrak: Pemasukan dan Pengeluaran
 * menentukan sendiri tanda nilainya (polimorfisme lewat getNilaiBersih()).
 */
public abstract class ArusKas {
    protected int id;
    protected LocalDate tanggal;
    protected String kategori;
    protected String keterangan;
    protected double jumlah;
    protected boolean otomatis; // true = berasal dari transaksi cuci, tidak bisa diubah manual

    protected ArusKas(int id, LocalDate tanggal, String kategori, String keterangan, double jumlah, boolean otomatis) {
        if (jumlah < 0) throw new IllegalArgumentException("Jumlah tidak boleh negatif");
        this.id = id;
        this.tanggal = tanggal;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.jumlah = jumlah;
        this.otomatis = otomatis;
    }

    /** "PEMASUKAN" atau "PENGELUARAN" (sama dengan nilai ENUM di database). */
    public abstract String getJenis();

    /** Nilai bertanda: positif untuk pemasukan, negatif untuk pengeluaran. */
    public abstract double getNilaiBersih();

    public static ArusKas buat(String jenis, int id, LocalDate tanggal, String kategori, String keterangan,
                               double jumlah, boolean otomatis) {
        if ("PENGELUARAN".equals(jenis)) return new Pengeluaran(id, tanggal, kategori, keterangan, jumlah);
        return new Pemasukan(id, tanggal, kategori, keterangan, jumlah, otomatis);
    }

    public int getId() { return id; }
    public LocalDate getTanggal() { return tanggal; }
    public String getKategori() { return kategori; }
    public String getKeterangan() { return keterangan; }
    public double getJumlah() { return jumlah; }
    public boolean isOtomatis() { return otomatis; }
}
