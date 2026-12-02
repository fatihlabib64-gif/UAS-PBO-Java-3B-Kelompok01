package carwash.model;

public class CuciHydraulic extends PaketCuci {
    private static final double BIAYA_LIFT = 15000;

    public CuciHydraulic(int id, String kode, String nama, double harga, int durasi, String material, String deskripsi) {
        super(id, kode, nama, harga, durasi, material, deskripsi);
    }

    @Override public String getJenis() { return "HYDRAULIC"; }

    @Override
    public double hitungHarga(UkuranKendaraan u) {
        return (hargaDasar + BIAYA_LIFT) * u.getFaktorHarga();
    }

    @Override
    public int hitungDurasi(UkuranKendaraan u) {
        return (int) Math.round(durasiDasar * u.getFaktorDurasi());
    }
}
