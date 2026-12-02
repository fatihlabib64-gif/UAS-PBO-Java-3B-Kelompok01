package carwash.model;

public class CuciReguler extends PaketCuci {
    public CuciReguler(int id, String kode, String nama, double harga, int durasi, String material, String deskripsi) {
        super(id, kode, nama, harga, durasi, material, deskripsi);
    }

    @Override public String getJenis() { return "REGULER"; }

    @Override
    public double hitungHarga(UkuranKendaraan u) {
        return hargaDasar * u.getFaktorHarga();
    }

    @Override
    public int hitungDurasi(UkuranKendaraan u) {
        return (int) Math.round(durasiDasar * u.getFaktorDurasi());
    }
}
