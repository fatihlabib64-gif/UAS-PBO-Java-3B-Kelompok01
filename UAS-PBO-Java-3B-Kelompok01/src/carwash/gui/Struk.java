package carwash.gui;

import carwash.database.*;
import carwash.logic.*;
import carwash.model.*;
import carwash.ui.Gaya;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Membuat teks struk, menampilkan pratinjau, dan mengirimnya ke printer (kertas thermal 80 mm). */
final class Struk {
    private static final int LEBAR = 32; // jumlah karakter per baris
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");

    private Struk() { }

    static List<String> susun(Transaksi t) {
        List<String> b = new ArrayList<>();
        b.add(tengah("CLEANRIDEWASH"));
        b.add(tengah("Cuci Mobil & Nano Coating"));
        b.add(garis());
        b.add(baris("No. Antrean", t.getKode()));
        b.add(baris("Cetak", LocalDateTime.now().format(TGL)));
        b.add(garis());
        b.add(baris("Pelanggan", t.getPelanggan().getNama()));
        String hp = t.getPelanggan().getNoHp();
        if (hp != null && !hp.isEmpty()) b.add(baris("No. HP", hp));
        b.add(baris("Plat", t.getKendaraan().getPlatNomor()));
        String merk = t.getKendaraan().getMerk();
        if (merk != null && !merk.isEmpty()) b.add(baris("Mobil", merk));
        b.add(baris("Ukuran", t.getKendaraan().getUkuran().name()));
        b.add(garis());
        b.add(t.getPaket().getNama());
        b.add(baris("  Durasi estimasi", Gaya.durasi(t.getPaket().hitungDurasi(t.getKendaraan().getUkuran()))));
        if (t.getDurasiAktual() != null) b.add(baris("  Durasi aktual", Gaya.durasi(t.getDurasiAktual())));
        b.add(baris("  Washer", t.getWasher() == null ? "-" : t.getWasher().getNama()));
        b.add(garis());
        b.add(baris("Jam masuk", t.getWaktuMasuk().format(TGL)));
        b.add(baris("Mulai cuci", t.getWaktuMulai() == null ? "-" : t.getWaktuMulai().format(TGL)));
        b.add(baris("Est. selesai", t.getEstimasiSelesai().format(TGL)));
        if (t.getWaktuSelesai() != null) {
            b.add(baris("Selesai", t.getWaktuSelesai().format(TGL)));
            int selisih = t.getSelisihMenit();
            b.add(baris("Selisih", selisih == 0 ? "Tepat waktu"
                    : selisih < 0 ? "Lebih cepat " + (-selisih) + " mnt" : "Terlambat " + selisih + " mnt"));
        }
        b.add(baris("Status", t.getStatus().getLabel()));
        b.add(garis());
        b.add(baris("TOTAL", Transaksi.rupiah(t.getTotal())));
        b.add(garis());
        b.add(tengah("Terima kasih"));
        b.add(tengah("Estimasi dapat berubah"));
        b.add(tengah("sesuai kondisi kendaraan"));
        return b;
    }

    static void tampilkan(Component induk, Transaksi t) {
        List<String> baris = susun(t);
        JTextArea area = new JTextArea(String.join("\n", baris));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(340, 460));

        Object[] pilihan = {"Cetak", "Tutup"};
        int jawab = JOptionPane.showOptionDialog(induk, sp, "Pratinjau Struk " + t.getKode(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, pilihan, pilihan[0]);
        if (jawab == 0) cetak(induk, baris);
    }

    private static void cetak(Component induk, List<String> baris) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Struk CleanRideWash");

        Font font = new Font(Font.MONOSPACED, Font.PLAIN, 9);
        int tinggiBaris = 12;
        double lebarKertas = 226;                         // 80 mm
        double tinggiKertas = baris.size() * tinggiBaris + 40;
        Paper kertas = new Paper();
        kertas.setSize(lebarKertas, tinggiKertas);
        kertas.setImageableArea(8, 8, lebarKertas - 16, tinggiKertas - 16);
        PageFormat pf = new PageFormat();
        pf.setPaper(kertas);

        job.setPrintable((g, format, halaman) -> {
            if (halaman > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) g;
            g2.translate(format.getImageableX(), format.getImageableY());
            g2.setColor(Color.BLACK);
            g2.setFont(font);
            int y = tinggiBaris;
            for (String s : baris) {
                g2.drawString(s, 0, y);
                y += tinggiBaris;
            }
            return Printable.PAGE_EXISTS;
        }, pf);

        if (!job.printDialog()) return;
        try {
            job.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(induk, "Struk gagal dicetak: " + ex.getMessage(),
                    "Kesalahan Printer", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String garis() {
        return "-".repeat(LEBAR);
    }

    private static String tengah(String s) {
        int spasi = Math.max(0, (LEBAR - s.length()) / 2);
        return " ".repeat(spasi) + s;
    }

    private static String baris(String kiri, String kanan) {
        int sisa = LEBAR - kiri.length() - kanan.length();
        if (sisa < 1) return kiri + " " + kanan;
        return kiri + " ".repeat(sisa) + kanan;
    }
}
