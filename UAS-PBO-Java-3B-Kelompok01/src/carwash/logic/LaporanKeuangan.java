package carwash.logic;

import carwash.model.ArusKas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Operasi perhitungan laporan pemasukan, pengeluaran, dan laba (harian / bulanan / tahunan). */
public class LaporanKeuangan {

    /** Satu baris tabel rekap. */
    public static class BarisRekap {
        private final String label;
        private double pemasukan;
        private double pengeluaran;

        BarisRekap(String label) { this.label = label; }

        void tambah(ArusKas a) {
            if (a.getNilaiBersih() >= 0) pemasukan += a.getJumlah();
            else pengeluaran += a.getJumlah();
        }

        public String getLabel() { return label; }
        public double getPemasukan() { return pemasukan; }
        public double getPengeluaran() { return pengeluaran; }
        public double getSaldo() { return pemasukan - pengeluaran; }
    }

    private final Periode periode;
    private final LocalDate acuan;
    private final List<ArusKas> data = new ArrayList<>();

    public LaporanKeuangan(Periode periode, LocalDate acuan, List<ArusKas> semua) {
        this.periode = periode;
        this.acuan = acuan;
        LocalDate dari = periode.awal(acuan), sampai = periode.akhir(acuan);
        for (ArusKas a : semua) { // hanya ambil yang masuk rentang periode
            if (!a.getTanggal().isBefore(dari) && !a.getTanggal().isAfter(sampai)) data.add(a);
        }
        data.sort(Comparator.comparing(ArusKas::getTanggal));
    }

    public double totalPemasukan() {
        double total = 0;
        for (ArusKas a : data) if (a.getNilaiBersih() > 0) total += a.getJumlah();
        return total;
    }

    public double totalPengeluaran() {
        double total = 0;
        for (ArusKas a : data) if (a.getNilaiBersih() < 0) total += a.getJumlah();
        return total;
    }

    /** Laba bersih = jumlah semua nilai bertanda (memanfaatkan polimorfisme ArusKas). */
    public double labaBersih() {
        double total = 0;
        for (ArusKas a : data) total += a.getNilaiBersih();
        return total;
    }

    /** Persentase laba terhadap pemasukan; 0 bila belum ada pemasukan. */
    public double marginPersen() {
        double masuk = totalPemasukan();
        return masuk == 0 ? 0 : labaBersih() / masuk * 100;
    }

    public int jumlahTransaksiCuci() {
        return AntreanManager.hitung(data, ArusKas::isOtomatis);
    }

    public List<BarisRekap> rekap() {
        Map<String, BarisRekap> grup = new LinkedHashMap<>();
        for (ArusKas a : data) {
            grup.computeIfAbsent(periode.kunciRekap(a), BarisRekap::new).tambah(a);
        }
        List<BarisRekap> hasil = new ArrayList<>(grup.values());
        if (periode == Periode.HARIAN) hasil.sort(Comparator.comparing(BarisRekap::getLabel));
        return hasil;
    }

    public List<ArusKas> getData() { return Collections.unmodifiableList(data); }
    public Periode getPeriode() { return periode; }
    public LocalDate getDari() { return periode.awal(acuan); }
    public LocalDate getSampai() { return periode.akhir(acuan); }
    public String getJudul() { return periode.judul(acuan); }
}
