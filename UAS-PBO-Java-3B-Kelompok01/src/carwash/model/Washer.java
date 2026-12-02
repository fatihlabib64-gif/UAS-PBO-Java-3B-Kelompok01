package carwash.model;

public class Washer {
    private int id;
    private String nama, spesialisasi, noHp, status;

    public Washer(int id, String nama, String spesialisasi, String noHp, String status) {
        this.id = id;
        this.nama = nama;
        this.spesialisasi = spesialisasi;
        this.noHp = noHp;
        this.status = status;
    }

    public boolean isTersedia() { return "TERSEDIA".equals(status); }

    public boolean bisaMenangani(PaketCuci p) {
        return "DETAILER".equals(spesialisasi) || !(p instanceof NanoCoating);
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getSpesialisasi() { return spesialisasi; }
    public String getNoHp() { return noHp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
