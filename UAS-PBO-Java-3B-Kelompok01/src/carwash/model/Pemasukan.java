package carwash.model;

import java.time.LocalDate;

public class Pemasukan extends ArusKas {
    public Pemasukan(int id, LocalDate tanggal, String kategori, String keterangan, double jumlah, boolean otomatis) {
        super(id, tanggal, kategori, keterangan, jumlah, otomatis);
    }

    @Override public String getJenis() { return "PEMASUKAN"; }

    @Override public double getNilaiBersih() { return jumlah; }
}
