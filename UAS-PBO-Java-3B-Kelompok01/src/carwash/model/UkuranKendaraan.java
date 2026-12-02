package carwash.model;

public enum UkuranKendaraan {
    KECIL("Kecil (City Car)", 1.0, 1.0),
    SEDANG("Sedang (Sedan / MPV)", 1.2, 1.25),
    BESAR("Besar (SUV / Pick-up)", 1.5, 1.5);

    private final String label;
    private final double faktorHarga;
    private final double faktorDurasi;

    UkuranKendaraan(String label, double faktorHarga, double faktorDurasi) {
        this.label = label;
        this.faktorHarga = faktorHarga;
        this.faktorDurasi = faktorDurasi;
    }

    public double getFaktorHarga() { return faktorHarga; }
    public double getFaktorDurasi() { return faktorDurasi; }

    @Override
    public String toString() { return label; }
}
