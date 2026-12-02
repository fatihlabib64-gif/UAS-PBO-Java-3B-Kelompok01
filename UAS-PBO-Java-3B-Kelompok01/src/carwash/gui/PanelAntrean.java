package carwash.gui;

import carwash.database.*;
import carwash.logic.*;
import carwash.model.*;
import carwash.ui.Gaya;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static carwash.ui.Gaya.*;

class PanelAntrean extends PanelData {
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");
    private final List<Transaksi> tampil = new ArrayList<>(); // baris yang sedang tampil di tabel

    private final DefaultTableModel model = model(
            "Kode Antrean", "Pelanggan", "Plat", "Ukuran", "Paket", "Washer", "Masuk", "Mulai Cuci", "Est. Selesai", "Selesai", "Total", "Status");
    private final JTable tabel = new JTable(model);
    private final JTextField txtCari = input(new JTextField(18));
    private final JLabel lblRingkasan = label(" ", Font.PLAIN, 13, TEKS);

    private final JTextField txtNama = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JTextField txtPlat = new JTextField();
    private final JTextField txtMerk = new JTextField();
    private final JComboBox<UkuranKendaraan> cmbUkuran = new JComboBox<>(UkuranKendaraan.values());
    private final JComboBox<PaketCuci> cmbPaket = new JComboBox<>();
    private final JTextArea txtRincian = new JTextArea(5, 20);
    private final JButton btnSimpan = tombol("Simpan", HIJAU);
    private final JButton btnReset = tombol("Reset", SLATE);
    private final JButton btnMulai = tombol("Mulai Cuci", UTAMA);
    private final JButton btnSelesai = tombol("Selesai", BIRU);
    private final JButton btnCetak = tombol("Cetak Struk", ORANYE);
    private final JButton btnHapus = tombol("Hapus", MERAH);
    private final JButton btnMuat = tombol("Muat Ulang", SLATE);

    PanelAntrean(CarWashGUI app) {
        super(app);

        // tabel antrean
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cari.setOpaque(false);
        cari.add(label("Cari:", Font.PLAIN, 14, TEKS));
        cari.add(txtCari);
        cari.add(label("   Klik 2x baris untuk memajukan status", Font.ITALIC, 12, ABU));

        JPanel badanKiri = new JPanel(new BorderLayout(0, 10));
        badanKiri.setOpaque(false);
        badanKiri.add(cari, BorderLayout.NORTH);
        badanKiri.add(tabel(tabel), BorderLayout.CENTER);
        badanKiri.add(lblRingkasan, BorderLayout.SOUTH);
        JPanel kiri = kartu("Antrean Hari Ini");
        kiri.add(badanKiri, BorderLayout.CENTER);
        int[] lebar = {118, 100, 80, 62, 130, 56, 52, 70, 80, 62, 90, 80};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

        // form transaksi
        txtRincian.setEditable(false);
        txtRincian.setLineWrap(true);
        txtRincian.setWrapStyleWord(true);
        txtRincian.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        txtRincian.setBackground(PILIH);
        txtRincian.setForeground(TEKS);
        txtRincian.setBorder(new javax.swing.border.EmptyBorder(8, 10, 8, 10));

        JPanel badanKanan = new JPanel(new BorderLayout(0, 12));
        badanKanan.setOpaque(false);
        badanKanan.add(formulir(
                new String[] {"Nama Pelanggan", "No. HP", "Plat Nomor", "Merk Mobil", "Ukuran Mobil", "Paket"},
                new JComponent[] {txtNama, txtHp, txtPlat, txtMerk, cmbUkuran, cmbPaket}), BorderLayout.NORTH);
        badanKanan.add(txtRincian, BorderLayout.CENTER);
        badanKanan.add(barisTombol(btnSimpan, btnReset, btnMulai, btnSelesai, btnCetak, btnHapus, btnMuat), BorderLayout.SOUTH);
        JPanel kanan = kartu("Data Transaksi Baru");
        kanan.setPreferredSize(new Dimension(370, 0));
        kanan.add(badanKanan, BorderLayout.CENTER);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
        pasangEvent();
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simpan();
            }
        });

        btnReset.addActionListener(e -> reset());
        btnMulai.addActionListener(e -> mulaiCuci());
        btnSelesai.addActionListener(e -> tandaiSelesai());
        btnCetak.addActionListener(e -> cetakStruk());
        btnHapus.addActionListener(e -> hapus());
        btnMuat.addActionListener(e -> muatData());

        // tekan enter untuk simpan
        for (JTextField f : new JTextField[] {txtNama, txtHp, txtPlat, txtMerk}) f.addActionListener(e -> simpan());

        // rincian dihitung ulang kalau ukuran/paket diganti
        cmbUkuran.addActionListener(e -> perbaruiRincian());
        cmbPaket.addActionListener(e -> perbaruiRincian());

        // no hp hanya boleh angka
        txtHp.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && !Character.isISOControl(e.getKeyChar())) e.consume();
            }
        });

        // pencarian
        txtCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                tampilkanTabel();
            }
        });

        // isi otomatis kalau plat sudah pernah datang
        txtPlat.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                isiOtomatis();
            }
        });

        // double klik untuk ubah status
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Transaksi t = terpilih();
                if (e.getClickCount() == 2 && t != null) {
                    if (t.getStatus() == Transaksi.Status.MENUNGGU) mulaiCuci();
                    else if (t.getStatus() == Transaksi.Status.DICUCI) tandaiSelesai();
                }
            }
        });
    }

    @Override
    void muatData() {
        try {
            manager().muatPaket(app.paketDAO.ambilSemua());
            Object pilihan = cmbPaket.getSelectedItem();
            cmbPaket.removeAllItems();
            for (PaketCuci p : manager().getSemuaPaket()) cmbPaket.addItem(p);
            if (pilihan != null) cmbPaket.setSelectedItem(manager().getPaket(((PaketCuci) pilihan).getKode()));

            manager().muatUlang(app.transaksiDAO.ambilAntreanHariIni(manager()));
            for (Kendaraan k : app.transaksiDAO.ambilSemuaKendaraan()) manager().daftarkanKendaraan(k);
            app.setStatusDb(true);
        } catch (SQLException ex) {
            manager().muatUlang(new ArrayList<>());
            app.setStatusDb(false);
            gagal(ex);
        }
        tampilkanTabel();
        perbaruiRincian();
    }

    private void simpan() {
        String nama = txtNama.getText().trim();
        String plat = AntreanManager.normalisasiPlat(txtPlat.getText());
        PaketCuci paket = (PaketCuci) cmbPaket.getSelectedItem();

        // validasi
        if (nama.isEmpty() || plat.isEmpty() || paket == null) {
            JOptionPane.showMessageDialog(this, "Nama pelanggan, plat nomor, dan paket wajib diisi.",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!plat.matches("[A-Z]{1,2} ?\\d{1,4} ?[A-Z]{0,3}")) {
            JOptionPane.showMessageDialog(this, "Format plat tidak valid. Contoh: T 1234 AB",
                    "Data tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int no = app.transaksiDAO.simpan(nama, txtHp.getText().trim(), plat, txtMerk.getText().trim(),
                    ukuran(), paket);
            muatData();
            reset();
            int cetak = JOptionPane.showConfirmDialog(this, "Antrean " + Transaksi.kode(LocalDateTime.now(), no)
                    + " untuk " + plat + " berhasil disimpan.\nCetak struk sekarang?",
                    "Tersimpan", JOptionPane.YES_NO_OPTION);
            if (cetak == JOptionPane.YES_OPTION) {
                for (Transaksi t : manager().getAntrean()) {
                    if (t.getNomorAntrean() == no) Struk.tampilkan(this, t);
                }
            }
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void mulaiCuci() {
        Transaksi t = terpilih();
        if (t == null || t.getStatus() != Transaksi.Status.MENUNGGU) {
            JOptionPane.showMessageDialog(this, "Pilih antrean yang berstatus Menunggu.");
            return;
        }
        try {
            String washer = app.transaksiDAO.mulaiCuci(t.getIdTransaksi(),
                    t.getPaket().hitungDurasi(t.getKendaraan().getUkuran())); // alokasi washer
            muatData();
            JOptionPane.showMessageDialog(this, t.getKendaraan().getPlatNomor() + " mulai dicuci oleh " + washer + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tidak bisa memulai", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cetakStruk() {
        Transaksi t = terpilih();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Pilih antrean yang akan dicetak struknya.");
            return;
        }
        Struk.tampilkan(this, t);
    }

    private void tandaiSelesai() {
        Transaksi t = terpilih();
        if (t == null || t.getStatus() != Transaksi.Status.DICUCI) {
            JOptionPane.showMessageDialog(this, "Pilih antrean yang sedang Dicuci.");
            return;
        }
        try {
            app.transaksiDAO.tandaiSelesai(t.getIdTransaksi());
            muatData();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void hapus() {
        Transaksi t = terpilih();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Pilih antrean yang akan dihapus.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus antrean " + t.getKode() + " ("
                + t.getKendaraan().getPlatNomor() + ")?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;
        try {
            app.transaksiDAO.hapus(t.getIdTransaksi());
            muatData();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void isiOtomatis() {
        Kendaraan k = manager().cariKendaraan(txtPlat.getText());
        if (k == null) return;
        txtPlat.setText(k.getPlatNomor());
        txtMerk.setText(k.getMerk());
        cmbUkuran.setSelectedItem(k.getUkuran());
        if (k.getPemilik() != null && txtNama.getText().trim().isEmpty()) {
            txtNama.setText(k.getPemilik().getNama());
            txtHp.setText(k.getPemilik().getNoHp());
        }
    }

    private void perbaruiRincian() {
        PaketCuci p = (PaketCuci) cmbPaket.getSelectedItem();
        if (p == null) { txtRincian.setText("Belum ada paket."); return; }
        int durasi = p.hitungDurasi(ukuran());
        txtRincian.setText("Jenis    : " + p.getJenis()
                + "\nMaterial : " + p.getMaterial()
                + "\nDurasi   : " + durasi(durasi)
                + "\nSelesai  : +/- pukul " + LocalDateTime.now().plusMinutes(durasi).format(JAM)
                + "\nTotal    : " + Transaksi.rupiah(p.hitungHarga(ukuran())));
    }

    private void tampilkanTabel() {
        model.setRowCount(0);
        tampil.clear();
        for (Transaksi t : manager().getAntrean()) {
            if (!t.cocokDengan(txtCari.getText().trim())) continue;
            tampil.add(t);
            model.addRow(new Object[] {
                t.getKode(), t.getPelanggan().getNama(), t.getKendaraan().getPlatNomor(),
                t.getKendaraan().getUkuran().name(), t.getPaket().getNama(),
                t.getWasher() == null ? "-" : t.getWasher().getNama().split(" ")[0],
                t.getWaktuMasuk().format(JAM),
                t.getWaktuMulai() == null ? "-" : t.getWaktuMulai().format(JAM),
                t.getEstimasiSelesai().format(JAM),
                t.getWaktuSelesai() == null ? "-" : t.getWaktuSelesai().format(JAM), Transaksi.rupiah(t.getTotal()), t.getStatus()
            });
        }
        Transaksi berikut = manager().antreanBerikutnya();
        lblRingkasan.setText("Antrean " + manager().size()
                + "   |   Menunggu " + manager().hitungStatus(Transaksi.Status.MENUNGGU)
                + "   |   Dicuci " + manager().hitungStatus(Transaksi.Status.DICUCI)
                + "   |   Selesai " + manager().hitungStatus(Transaksi.Status.SELESAI)
                + "   |   Mobil berbeda " + manager().platUnikHariIni().size()
                + "   |   Berikutnya " + (berikut == null ? "-" : berikut.getKendaraan().getPlatNomor())
                + "   |   Pendapatan " + Transaksi.rupiah(manager().totalPendapatan()));
    }

    private Transaksi terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : tampil.get(baris);
    }

    private UkuranKendaraan ukuran() {
        return (UkuranKendaraan) cmbUkuran.getSelectedItem();
    }

    private AntreanManager manager() {
        return app.manager;
    }

    private void reset() {
        for (JTextField f : new JTextField[] {txtNama, txtHp, txtPlat, txtMerk}) f.setText("");
        cmbUkuran.setSelectedIndex(0);
        if (cmbPaket.getItemCount() > 0) cmbPaket.setSelectedIndex(0);
        tabel.clearSelection();
        txtNama.requestFocus();
    }
}
