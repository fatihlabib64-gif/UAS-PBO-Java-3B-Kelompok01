package carwash;

import carwash.logic.AntreanManager;
import carwash.logic.LaporanKeuangan;
import carwash.logic.Periode;
import carwash.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Demo konsol tanpa database: menguji kelas model dan operasi perhitungan. */
public class DemoKonsol {
    public static void main(String[] args) {
        List<Washer> washers = new ArrayList<>();
        washers.add(new Washer(1, "Budi", "CUCI", "0812", "TERSEDIA"));
        washers.add(new Washer(2, "Rizky", "DETAILER", "0813", "TERSEDIA"));

        AntreanManager manager = new AntreanManager();
        // data paket contoh
        manager.daftarkanPaket(new CuciReguler(1, "REG-01", "Cuci Reguler Basic", 40000, 30, "Shampoo pH netral", "-"));
        manager.daftarkanPaket(new CuciHydraulic(3, "HYD-01", "Hydraulic Snow Foam", 90000, 60, "Snow foam", "-"));
        manager.daftarkanPaket(new NanoCoating(5, "NAN-01", "Nano Ceramic 1 Layer", 750000, 240, "Nano ceramic 9H", "-"));

        Pelanggan p1 = new Pelanggan(1, "Rizal Hakim", "08123456789");
        Pelanggan p2 = new Pelanggan(2, "Bagas Pratama", "08571234567");
        Kendaraan k1 = new Kendaraan("T 1234 AB", "Honda Brio", UkuranKendaraan.KECIL, p1);
        Kendaraan k2 = new Kendaraan("T 5678 CD", "Toyota Fortuner", UkuranKendaraan.BESAR, p2);

        Transaksi t1 = new Transaksi(p1, k1, manager.getPaket("HYD-01"));
        Transaksi t2 = new Transaksi(p2, k2, manager.getPaket("NAN-01"));
        manager.tambah(t1);
        manager.tambah(t2);

        System.out.println("Jumlah antrean (ArrayList)      : " + manager.size());
        System.out.println("Kendaraan terdaftar (HashMap)   : " + manager.jumlahKendaraanTerdaftar());
        Kendaraan cari = manager.cariKendaraan("t 5678 cd");
        System.out.println("Cari plat 't 5678 cd'           : " + cari.getMerk() + " milik " + cari.getPemilik().getNama());
        System.out.println("Paket tersedia (LinkedHashMap)  : " + manager.getSemuaPaket().size());
        Transaksi t3 = new Transaksi(p1, k1, manager.getPaket("REG-01")); // plat yang sama datang lagi
        manager.tambah(t3);
        System.out.println("Isi ArrayList setelah ditambah  : " + manager.size() + " transaksi");
        System.out.println("Plat unik (HashSet)             : " + manager.platUnikHariIni());
        System.out.println("===========================");

        // cari washer yang tersedia
        for (Washer w : washers) {
            if (w.isTersedia() && w.bisaMenangani(t1.getPaket())) {
                t1.mulaiCuci(w);
                break;
            }
        }
        t1.cetak();
        t1.selesai();
        System.out.println("Antrean berikutnya (Iterator)   : " + manager.antreanBerikutnya().getKode());
        System.out.println("---------------------------");
        for (Washer w : washers) { // nano coating harus detailer
            if (w.isTersedia() && w.bisaMenangani(t2.getPaket())) { t2.mulaiCuci(w); break; }
        }
        t2.cetak();

        System.out.println("Selesai  : " + manager.hitungStatus(Transaksi.Status.SELESAI));
        System.out.println("Menunggu : " + manager.hitungStatus(Transaksi.Status.MENUNGGU));
        System.out.println("Omzet    : " + Transaksi.rupiah(manager.totalPendapatan()));

        // ===== laporan keuangan (operasi perhitungan) =====
        LocalDate hariIni = LocalDate.now();
        List<ArusKas> kas = new ArrayList<>();
        kas.add(new Pemasukan(1, hariIni, "Jasa Cuci", "HYD-01 T 1234 AB", t1.getTotal(), true));
        kas.add(new Pemasukan(2, hariIni.withDayOfMonth(1), "Jasa Cuci", "REG-01", 40000, true));
        kas.add(new Pengeluaran(3, hariIni, "Bahan Cuci", "Shampoo 5 liter", 85000));
        kas.add(new Pengeluaran(4, hariIni.withDayOfMonth(1), "Listrik & Air", "Token listrik", 200000));
        kas.add(new Pengeluaran(5, hariIni.minusYears(1), "Peralatan", "Tahun lalu, tidak ikut dihitung", 999999));

        System.out.println("===========================");
        for (Periode periode : Periode.values()) {
            LaporanKeuangan lap = new LaporanKeuangan(periode, hariIni, kas);
            System.out.printf("%-8s %-28s masuk %-11s keluar %-11s laba %s%n", periode, lap.getJudul(),
                    Transaksi.rupiah(lap.totalPemasukan()), Transaksi.rupiah(lap.totalPengeluaran()),
                    Transaksi.rupiah(lap.labaBersih()));
        }
    }
}
