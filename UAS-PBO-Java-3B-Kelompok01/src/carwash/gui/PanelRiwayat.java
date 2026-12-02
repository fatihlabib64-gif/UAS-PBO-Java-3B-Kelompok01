package carwash.gui;

import carwash.database.*;
import carwash.logic.*;
import carwash.model.*;
import carwash.ui.Gaya;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

import static carwash.ui.Gaya.*;

class PanelRiwayat extends PanelData {
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yy HH:mm");

    private final DefaultTableModel model = model(
            "Tanggal", "Kode Antrean", "Pelanggan", "Plat", "Paket", "Washer", "Total", "Status");
    private final JTable tabel = new JTable(model);
    private final JTextField txtCari = input(new JTextField(20));
    private final JButton btnCari = tombol("Cari", UTAMA);
    private final JLabel lblKunjungan = label("-", Font.BOLD, 20, HEADER);
    private final JLabel lblMobil = label("-", Font.BOLD, 20, HEADER);
    private final JLabel lblBelanja = label("-", Font.BOLD, 20, HIJAU);
    private final JLabel lblFavorit = label("-", Font.BOLD, 15, UTAMA);

    PanelRiwayat(CarWashGUI app) {
        super(app);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cari.setOpaque(false);
        cari.add(label("Cari nama / plat / no. HP:", Font.PLAIN, 14, TEKS));
        cari.add(txtCari);
        cari.add(btnCari);

        JPanel badanKiri = new JPanel(new BorderLayout(0, 10));
        badanKiri.setOpaque(false);
        badanKiri.add(cari, BorderLayout.NORTH);
        badanKiri.add(tabel(tabel), BorderLayout.CENTER);
        JPanel kiri = kartu("Riwayat Layanan");
        kiri.add(badanKiri, BorderLayout.CENTER);
        int[] lebar = {112, 112, 118, 82, 145, 62, 92, 72};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

        JPanel angka = new JPanel(new GridLayout(8, 1, 0, 2));
        angka.setOpaque(false);
        angka.add(label("Jumlah kunjungan", Font.PLAIN, 13, ABU));    angka.add(lblKunjungan);
        angka.add(label("Mobil berbeda", Font.PLAIN, 13, ABU));       angka.add(lblMobil);
        angka.add(label("Total belanja", Font.PLAIN, 13, ABU));       angka.add(lblBelanja);
        angka.add(label("Paket paling sering", Font.PLAIN, 13, ABU)); angka.add(lblFavorit);
        JPanel kanan = kartu("Ringkasan Hasil Pencarian");
        kanan.setPreferredSize(new Dimension(300, 0));
        kanan.add(diAtas(angka), BorderLayout.CENTER);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);

        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData()); // Enter di kolom cari
    }

    @Override
    void muatData() {
        List<Transaksi> data = new ArrayList<>();
        try {
            app.manager.muatPaket(app.paketDAO.ambilSemua());
            data = app.transaksiDAO.ambilRiwayat(txtCari.getText(), app.manager);
            app.setStatusDb(true);
        } catch (SQLException ex) {
            app.setStatusDb(false);
            gagal(ex);
        }
        model.setRowCount(0);
        double total = 0;
        Set<String> mobil = new HashSet<>(); // plat unik
        Map<String, Integer> jumlahPaket = new HashMap<>(); // jumlah pemakaian tiap paket
        for (Transaksi t : data) {
            model.addRow(new Object[] {
                t.getWaktuMasuk().format(TGL), t.getKode(), t.getPelanggan().getNama(),
                t.getKendaraan().getPlatNomor(), t.getPaket().getNama(),
                t.getWasher() == null ? "-" : t.getWasher().getNama().split(" ")[0],
                Transaksi.rupiah(t.getTotal()), t.getStatus()
            });
            total += t.getTotal();
            mobil.add(t.getKendaraan().getPlatNomor());
            String nama = t.getPaket().getNama();
            if (jumlahPaket.containsKey(nama)) {
                jumlahPaket.put(nama, jumlahPaket.get(nama) + 1);
            } else {
                jumlahPaket.put(nama, 1);
            }
        }
        String favorit = "-";
        for (Map.Entry<String, Integer> e : jumlahPaket.entrySet()) {
            if (favorit.equals("-") || e.getValue() > jumlahPaket.get(favorit)) favorit = e.getKey();
        }
        lblKunjungan.setText(data.size() + " kali");
        lblMobil.setText(mobil.size() + " mobil");
        lblBelanja.setText(Transaksi.rupiah(total));
        lblFavorit.setText(favorit);
    }
}
