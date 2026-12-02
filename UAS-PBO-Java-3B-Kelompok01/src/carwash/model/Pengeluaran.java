package carwash.model;

import java.time.LocalDate;

public class Pengeluaran extends ArusKas {
    public Pengeluaran(int id, LocalDate tanggal, String kategori, String keterangan, double jumlah) {
        super(id, tanggal, kategori, keterangan, jumlah, false);
    }

    @Override public String getJenis() { return "PENGELUARAN"; }

    @Override public double getNilaiBersih() { return -jumlah; }
}
