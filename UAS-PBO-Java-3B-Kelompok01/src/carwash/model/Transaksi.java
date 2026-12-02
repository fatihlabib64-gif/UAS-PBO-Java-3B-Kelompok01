package carwash.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaksi {
    public enum Status {
        MENUNGGU("Menunggu"), DICUCI("Dicuci"), SELESAI("Selesai");

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }

        public static Status dariTeks(String teks) {
            for (Status s : values()) {
                if (s.label.equalsIgnoreCase(teks)) return s;
            }
            return MENUNGGU;
        }

        @Override public String toString() { return label; }
    }

    private static int counter = 0;

    public static String kode(LocalDateTime waktu, int nomor) {
        return "CRW-" + waktu.format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + String.format("%02d", nomor);
    }

    public String getKode() { return kode(waktuMasuk, nomorAntrean); }

    public static String rupiah(double nilai) {
        return (nilai < 0 ? "-Rp" : "Rp") + String.format(java.util.Locale.forLanguageTag("id-ID"), "%,.0f", Math.abs(nilai));
    }

    private int idTransaksi;
    private int nomorAntrean;
    private Pelanggan pelanggan;
    private Kendaraan kendaraan;
    private PaketCuci paket;
    private Washer washer;
    private LocalDateTime waktuMasuk;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private LocalDateTime estimasiSelesai;
    private double total;
    private Status status = Status.MENUNGGU;

    public Transaksi(Pelanggan pelanggan, Kendaraan kendaraan, PaketCuci paket) {
        this.nomorAntrean = ++counter;
        this.pelanggan = pelanggan;
        this.kendaraan = kendaraan;
        this.paket = paket;
        this.waktuMasuk = LocalDateTime.now();

        UkuranKendaraan ukuran = kendaraan.getUkuran();
        this.total = paket.hitungHarga(ukuran);
        this.estimasiSelesai = waktuMasuk.plusMinutes(paket.hitungDurasi(ukuran));

        pelanggan.tambahRiwayat(this);
    }

    public Transaksi(int idTransaksi, int nomorAntrean, Pelanggan pelanggan, Kendaraan kendaraan,
                     PaketCuci paket, Washer washer, LocalDateTime waktuMasuk,
                     LocalDateTime estimasiSelesai, double total, Status status) {
        this(idTransaksi, nomorAntrean, pelanggan, kendaraan, paket, washer, waktuMasuk, null,
             estimasiSelesai, total, status);
    }

    public Transaksi(int idTransaksi, int nomorAntrean, Pelanggan pelanggan, Kendaraan kendaraan,
                     PaketCuci paket, Washer washer, LocalDateTime waktuMasuk, LocalDateTime waktuMulai,
                     LocalDateTime estimasiSelesai, double total, Status status) {
        this.waktuMulai = waktuMulai;
        this.idTransaksi = idTransaksi;
        this.nomorAntrean = nomorAntrean;
        this.pelanggan = pelanggan;
        this.kendaraan = kendaraan;
        this.paket = paket;
        this.washer = washer;
        this.waktuMasuk = waktuMasuk;
        this.estimasiSelesai = estimasiSelesai;
        this.total = total;
        this.status = status;
        pelanggan.tambahRiwayat(this);
    }

    public void mulaiCuci(Washer w) {
        if (!w.isTersedia() || !w.bisaMenangani(paket)) {
            throw new IllegalStateException("Washer " + w.getNama() + " tidak bisa menangani paket ini");
        }
        this.washer = w;
        this.waktuMulai = LocalDateTime.now();
        this.estimasiSelesai = waktuMulai.plusMinutes(paket.hitungDurasi(kendaraan.getUkuran()));
        w.setStatus("BERTUGAS");
        this.status = Status.DICUCI;
    }

    public void selesai() {
        this.status = Status.SELESAI;
        this.waktuSelesai = LocalDateTime.now();
        if (washer != null) washer.setStatus("TERSEDIA");
    }

    public boolean cocokDengan(String kataKunci) {
        if (kataKunci == null || kataKunci.isEmpty()) return true;
        String k = kataKunci.toLowerCase();
        return pelanggan.getNama().toLowerCase().contains(k)
            || kendaraan.getPlatNomor().toLowerCase().contains(k)
            || (kendaraan.getMerk() != null && kendaraan.getMerk().toLowerCase().contains(k))
            || paket.getNama().toLowerCase().contains(k);
    }

    public void cetak() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm");
        System.out.println("Antrean   : " + getKode());
        System.out.println("Pelanggan : " + pelanggan.getNama());
        System.out.println("Kendaraan : " + kendaraan.getMerk() + " (" + kendaraan.getPlatNomor() + ")");
        System.out.println("Paket     : " + paket.getNama());
        System.out.println("Washer    : " + (washer == null ? "-" : washer.getNama()));
        System.out.println("Masuk     : " + f.format(waktuMasuk));
        System.out.println("Mulai Cuci: " + (waktuMulai == null ? "-" : f.format(waktuMulai)));
        System.out.println("Estimasi  : " + f.format(estimasiSelesai));
        System.out.println("Total     : " + rupiah(total));
        System.out.println("Status    : " + status);
        System.out.println("---------------------------");
    }

    public int getIdTransaksi() { return idTransaksi; }
    public int getNomorAntrean() { return nomorAntrean; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public Kendaraan getKendaraan() { return kendaraan; }
    public PaketCuci getPaket() { return paket; }
    public Washer getWasher() { return washer; }
    public LocalDateTime getWaktuMasuk() { return waktuMasuk; }
    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime w) { this.waktuSelesai = w; }

    /** Durasi pengerjaan sebenarnya (menit); null kalau belum selesai. */
    public Integer getDurasiAktual() {
        if (waktuMulai == null || waktuSelesai == null) return null;
        return (int) java.time.Duration.between(waktuMulai, waktuSelesai).toMinutes();
    }

    /** Selisih terhadap estimasi (menit): positif = terlambat, negatif = lebih cepat. */
    public Integer getSelisihMenit() {
        if (waktuSelesai == null) return null;
        return (int) java.time.Duration.between(estimasiSelesai, waktuSelesai).toMinutes();
    }
    public LocalDateTime getEstimasiSelesai() { return estimasiSelesai; }
    public double getTotal() { return total; }
    public Status getStatus() { return status; }
}
