package carwash.logic;

import carwash.model.ArusKas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Jenis laporan: menentukan rentang tanggal dan cara data direkap. */
public enum Periode {
    HARIAN("Harian", "Kategori"),
    BULANAN("Bulanan", "Tanggal"),
    TAHUNAN("Tahunan", "Bulan");

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private final String label;
    private final String satuanRekap;

    Periode(String label, String satuanRekap) {
        this.label = label;
        this.satuanRekap = satuanRekap;
    }

    /** Tanggal pertama periode yang memuat tanggal acuan. */
    public LocalDate awal(LocalDate acuan) {
        switch (this) {
            case HARIAN:  return acuan;
            case BULANAN: return acuan.withDayOfMonth(1);
            default:      return acuan.withDayOfYear(1);
        }
    }

    /** Tanggal terakhir periode (inklusif). */
    public LocalDate akhir(LocalDate acuan) {
        switch (this) {
            case HARIAN:  return acuan;
            case BULANAN: return acuan.withDayOfMonth(acuan.lengthOfMonth());
            default:      return acuan.withDayOfYear(acuan.lengthOfYear());
        }
    }

    public String judul(LocalDate acuan) {
        switch (this) {
            case HARIAN:  return acuan.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID));
            case BULANAN: return acuan.format(DateTimeFormatter.ofPattern("MMMM yyyy", ID));
            default:      return "Tahun " + acuan.getYear();
        }
    }

    /** Kunci pengelompokan rekap: harian per kategori, bulanan per tanggal, tahunan per bulan. */
    public String kunciRekap(ArusKas a) {
        switch (this) {
            case HARIAN:  return a.getKategori();
            case BULANAN: return a.getTanggal().format(DateTimeFormatter.ofPattern("dd MMM yyyy", ID));
            default:      return a.getTanggal().format(DateTimeFormatter.ofPattern("MMMM yyyy", ID));
        }
    }

    public String getSatuanRekap() { return satuanRekap; }

    @Override public String toString() { return label; }
}
