package carwash.logic;

import carwash.model.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class AntreanManager {
    private final List<Transaksi> antrean = new ArrayList<>();
    private final Map<String, Kendaraan> kendaraanTerdaftar = new HashMap<>();
    private final Map<String, PaketCuci> katalogPaket = new LinkedHashMap<>();

    public void muatPaket(List<PaketCuci> daftar) {
        katalogPaket.clear();
        for (PaketCuci p : daftar) katalogPaket.put(p.getKode(), p);
    }

    public void daftarkanPaket(PaketCuci p) {
        katalogPaket.put(p.getKode(), p);
    }

    public PaketCuci getPaket(String kode) {
        return katalogPaket.get(kode);
    }

    public Collection<PaketCuci> getSemuaPaket() {
        return katalogPaket.values();
    }

    public static String normalisasiPlat(String plat) {
        return plat == null ? "" : plat.trim().toUpperCase().replaceAll("\\s+", " ");
    }

    public void daftarkanKendaraan(Kendaraan k) {
        kendaraanTerdaftar.put(normalisasiPlat(k.getPlatNomor()), k);
    }

    public Kendaraan cariKendaraan(String plat) {
        return kendaraanTerdaftar.get(normalisasiPlat(plat));
    }

    public int jumlahKendaraanTerdaftar() {
        return kendaraanTerdaftar.size();
    }

    public void muatUlang(List<Transaksi> dataBaru) {
        antrean.clear();
        antrean.addAll(dataBaru);
        for (Transaksi t : dataBaru) {
            daftarkanKendaraan(t.getKendaraan());
        }
    }

    public void tambah(Transaksi t) {
        antrean.add(t);
        daftarkanKendaraan(t.getKendaraan());
    }

    public Transaksi get(int index) {
        return antrean.get(index);
    }

    public int size() {
        return antrean.size();
    }

    public List<Transaksi> getAntrean() {
        return Collections.unmodifiableList(antrean);
    }

    public static <T> int hitung(Collection<T> data, Predicate<T> syarat) {
        int n = 0;
        for (T item : data) {
            if (syarat.test(item)) n++;
        }
        return n;
    }

    public int hitungStatus(Transaksi.Status status) {
        return hitung(antrean, t -> t.getStatus() == status);
    }

    public Set<String> platUnikHariIni() {
        Set<String> plat = new HashSet<>();
        for (Transaksi t : antrean) {
            plat.add(t.getKendaraan().getPlatNomor());
        }
        return plat;
    }

    public Transaksi antreanBerikutnya() {
        Iterator<Transaksi> it = antrean.iterator();
        while (it.hasNext()) {
            Transaksi t = it.next();
            if (t.getStatus() == Transaksi.Status.MENUNGGU) return t;
        }
        return null;
    }

    public double totalPendapatan() {
        double total = 0;
        for (Transaksi t : antrean) total += t.getTotal();
        return total;
    }
}
