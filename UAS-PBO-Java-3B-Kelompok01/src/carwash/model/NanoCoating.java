package carwash.model;

public class NanoCoating extends PaketCuci {
    private static final double BIAYA_CAIRAN = 100000;
    private static final int WAKTU_CURING = 60;

    public NanoCoating(int id, String kode, String nama, double harga, int durasi, String material, String deskripsi) {
        super(id, kode, nama, harga, durasi, material, deskripsi);
    }

    @Override public String getJenis() { return "NANO_COATING"; }

    @Override
    public double hitungHarga(UkuranKendaraan u) {
        return hargaDasar * u.getFaktorHarga() + BIAYA_CAIRAN;
    }

    @Override
    public int hitungDurasi(UkuranKendaraan u) {
        return (int) Math.round(durasiDasar * u.getFaktorDurasi()) + WAKTU_CURING;
    }
}
