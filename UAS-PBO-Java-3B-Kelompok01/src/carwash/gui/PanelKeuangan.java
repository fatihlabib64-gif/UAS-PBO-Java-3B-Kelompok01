package carwash.gui;

import carwash.logic.LaporanKeuangan;
import carwash.logic.Periode;
import carwash.model.ArusKas;
import carwash.model.Transaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static carwash.ui.Gaya.*;

/** Menu Keuangan: laporan pemasukan & pengeluaran harian / bulanan / tahunan + CRUD catatan kas. */
class PanelKeuangan extends PanelData {
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String[] KATEGORI_KELUAR =
            {"Bahan Cuci", "Gaji Washer", "Listrik & Air", "Peralatan", "Sewa Tempat", "Perawatan Mesin", "Lain-lain"};
    private static final String[] KATEGORI_MASUK = {"Penjualan Produk", "Tip / Bonus", "Lain-lain"};

    private List<ArusKas> tampil = new ArrayList<>();
    private int idTerpilih = 0; // 0 = belum memilih catatan manual

    // filter laporan
    private final JComboBox<Periode> cmbPeriode = new JComboBox<>(Periode.values());
    private final JSpinner spnAcuan = spinnerTanggal();
    private final JButton btnTampilkan = tombol("Tampilkan", UTAMA);
    private final JLabel lblJudul = label(" ", Font.BOLD, 15, HEADER);

    // ringkasan
    private final JLabel lblMasuk = new JLabel("-");
    private final JLabel lblKeluar = new JLabel("-");
    private final JLabel lblLaba = new JLabel("-");
    private final JLabel lblMargin = new JLabel("-");
    private final JLabel lblCuci = new JLabel("-");

    // tabel
    private final DefaultTableModel modelRincian = model("Tanggal", "Jenis", "Kategori", "Keterangan", "Jumlah", "Sumber");
    private final JTable tabelRincian = new JTable(modelRincian);
    private final DefaultTableModel modelRekap = model("Kelompok", "Pemasukan", "Pengeluaran", "Laba Bersih");
    private final JTable tabelRekap = new JTable(modelRekap);
    private final JTabbedPane tab = new JTabbedPane();

    // form catatan
    private final JSpinner spnTanggal = spinnerTanggal();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"PENGELUARAN", "PEMASUKAN"});
    private final JComboBox<String> cmbKategori = new JComboBox<>(KATEGORI_KELUAR);
    private final JTextField txtKeterangan = new JTextField();
    private final JTextField txtJumlah = new JTextField();
    private final JButton btnTambah = tombol("Tambah", HIJAU);
    private final JButton btnUbah = tombol("Ubah", UTAMA);
    private final JButton btnHapus = tombol("Hapus", MERAH);
    private final JButton btnReset = tombol("Reset", SLATE);

    PanelKeuangan(CarWashGUI app) {
        super(app);

        // baris filter
        cmbPeriode.setSelectedItem(Periode.BULANAN);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.setOpaque(false);
        filter.add(label("Laporan:", Font.PLAIN, 14, TEKS));
        filter.add(input(cmbPeriode));
        filter.add(label("  Tanggal acuan:", Font.PLAIN, 14, TEKS));
        filter.add(input(spnAcuan));
        filter.add(btnTampilkan);
        filter.add(label("   ", Font.PLAIN, 14, TEKS));
        filter.add(lblJudul);

        // kotak ringkasan
        JPanel ringkasan = new JPanel(new GridLayout(1, 5, 10, 0));
        ringkasan.setOpaque(false);
        ringkasan.add(kotakAngka("Total Pemasukan", lblMasuk, HIJAU));
        ringkasan.add(kotakAngka("Total Pengeluaran", lblKeluar, MERAH));
        ringkasan.add(kotakAngka("Laba Bersih", lblLaba, BIRU));
        ringkasan.add(kotakAngka("Margin Laba", lblMargin, ORANYE));
        ringkasan.add(kotakAngka("Mobil Selesai", lblCuci, UTAMA));

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(filter, BorderLayout.NORTH);
        atas.add(ringkasan, BorderLayout.CENTER);

        tab.setFont(font(Font.BOLD, 13));
        tab.addTab("Rincian Arus Kas", tabel(tabelRincian));
        tab.addTab("Rekap", tabel(tabelRekap));
        int[] lebar = {90, 125, 120, 290, 110, 75};
        for (int i = 0; i < lebar.length; i++) tabelRincian.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

        JPanel badanKiri = new JPanel(new BorderLayout(0, 12));
        badanKiri.setOpaque(false);
        badanKiri.add(atas, BorderLayout.NORTH);
        badanKiri.add(tab, BorderLayout.CENTER);
        badanKiri.add(label("Pemasukan jasa cuci tercatat otomatis dari transaksi berstatus Selesai.",
                Font.ITALIC, 12, ABU), BorderLayout.SOUTH);
        JPanel kiri = kartu("Laporan Keuangan");
        kiri.add(badanKiri, BorderLayout.CENTER);

        // form catatan manual
        cmbKategori.setEditable(true);
        JPanel badanKanan = new JPanel(new BorderLayout(0, 14));
        badanKanan.setOpaque(false);
        badanKanan.add(formulir(new String[] {"Tanggal", "Jenis", "Kategori", "Keterangan", "Jumlah (Rp)"},
                new JComponent[] {spnTanggal, cmbJenis, cmbKategori, txtKeterangan, txtJumlah}), BorderLayout.NORTH);
        badanKanan.add(label("<html>Catat pengeluaran operasional (sabun, gaji, listrik, dll.) "
                + "atau pemasukan di luar jasa cuci. Klik baris manual di tabel untuk mengubah / menghapus.</html>",
                Font.ITALIC, 12, ABU), BorderLayout.CENTER);
        badanKanan.add(barisTombol(btnTambah, btnUbah, btnHapus, btnReset), BorderLayout.SOUTH);
        JPanel kanan = kartu("Catat Pemasukan / Pengeluaran");
        kanan.setPreferredSize(new Dimension(360, 0));
        kanan.add(diAtas(badanKanan), BorderLayout.CENTER);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
        pasangEvent();
    }

    private void pasangEvent() {
        btnTampilkan.addActionListener(e -> muatData());
        cmbPeriode.addActionListener(e -> muatData());
        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        cmbJenis.addActionListener(e -> isiKategori());
        tabelRincian.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabelRincian.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) isiForm(tampil.get(baris));
        });
    }

    @Override
    void muatData() {
        Periode periode = (Periode) cmbPeriode.getSelectedItem();
        LocalDate acuan = keLocalDate(spnAcuan);
        List<ArusKas> data = new ArrayList<>();
        try {
            data = app.keuanganDAO.ambil(periode.awal(acuan), periode.akhir(acuan));
            app.setStatusDb(true);
        } catch (SQLException ex) {
            app.setStatusDb(false);
            gagal(ex);
        }
        LaporanKeuangan lap = new LaporanKeuangan(periode, acuan, data); // semua perhitungan di kelas ini
        tampilkan(lap);
    }

    private void tampilkan(LaporanKeuangan lap) {
        lblJudul.setText(lap.getJudul() + "   (" + lap.getDari().format(TGL) + " s/d " + lap.getSampai().format(TGL) + ")");
        lblMasuk.setText(Transaksi.rupiah(lap.totalPemasukan()));
        lblKeluar.setText(Transaksi.rupiah(lap.totalPengeluaran()));
        lblLaba.setText(Transaksi.rupiah(lap.labaBersih()));
        lblLaba.setForeground(lap.labaBersih() >= 0 ? BIRU : MERAH);
        lblMargin.setText(lap.totalPemasukan() == 0 ? "-" : String.format("%.1f%%", lap.marginPersen()));
        lblCuci.setText(lap.jumlahTransaksiCuci() + " mobil");

        tampil = new ArrayList<>(lap.getData());
        modelRincian.setRowCount(0);
        for (ArusKas a : tampil) {
            modelRincian.addRow(new Object[] {a.getTanggal().format(TGL), a.getJenis(), a.getKategori(),
                    a.getKeterangan(), Transaksi.rupiah(a.getJumlah()), a.isOtomatis() ? "Transaksi" : "Manual"});
        }

        modelRekap.setColumnIdentifiers(new Object[] {lap.getPeriode().getSatuanRekap(),
                "Pemasukan", "Pengeluaran", "Laba Bersih"});
        modelRekap.setRowCount(0);
        for (LaporanKeuangan.BarisRekap r : lap.rekap()) {
            modelRekap.addRow(new Object[] {r.getLabel(), Transaksi.rupiah(r.getPemasukan()),
                    Transaksi.rupiah(r.getPengeluaran()), Transaksi.rupiah(r.getSaldo())});
        }
        modelRekap.addRow(new Object[] {"TOTAL", Transaksi.rupiah(lap.totalPemasukan()),
                Transaksi.rupiah(lap.totalPengeluaran()), Transaksi.rupiah(lap.labaBersih())});
        tab.setTitleAt(1, "Rekap per " + lap.getPeriode().getSatuanRekap());
    }

    private ArusKas bacaForm() {
        String kategori = String.valueOf(cmbKategori.getEditor().getItem()).trim();
        if (kategori.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kategori wajib diisi.");
            return null;
        }
        double jumlah;
        try {
            jumlah = Double.parseDouble(txtJumlah.getText().replace(".", "").replace(",", "").trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka, contoh 150000.");
            return null;
        }
        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.");
            return null;
        }
        return ArusKas.buat((String) cmbJenis.getSelectedItem(), idTerpilih, keLocalDate(spnTanggal),
                kategori, txtKeterangan.getText().trim(), jumlah, false);
    }

    private void simpan(boolean ubah) {
        if (ubah && idTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih catatan manual di tabel terlebih dahulu.");
            return;
        }
        if (!ubah) idTerpilih = 0;
        ArusKas a = bacaForm();
        if (a == null) return;
        try {
            if (ubah) app.keuanganDAO.ubah(a);
            else app.keuanganDAO.tambah(a, app.pengguna.getId());
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih catatan manual di tabel terlebih dahulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus catatan " + cmbKategori.getSelectedItem() + " sebesar Rp"
                + txtJumlah.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            app.keuanganDAO.hapus(idTerpilih);
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void isiForm(ArusKas a) {
        if (a.isOtomatis()) { // pemasukan dari transaksi tidak boleh diubah di sini
            reset();
            JOptionPane.showMessageDialog(this, "Baris ini berasal dari transaksi cuci dan tidak bisa diubah manual.\n"
                    + "Kelola lewat menu Antrean Cuci.");
            return;
        }
        idTerpilih = a.getId();
        spnTanggal.setValue(Date.from(a.getTanggal().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        cmbJenis.setSelectedItem(a.getJenis());
        cmbKategori.setSelectedItem(a.getKategori());
        txtKeterangan.setText(a.getKeterangan());
        txtJumlah.setText(String.valueOf((long) a.getJumlah()));
    }

    private void isiKategori() {
        String[] daftar = "PEMASUKAN".equals(cmbJenis.getSelectedItem()) ? KATEGORI_MASUK : KATEGORI_KELUAR;
        cmbKategori.setModel(new DefaultComboBoxModel<>(daftar));
    }

    private void reset() {
        idTerpilih = 0;
        spnTanggal.setValue(new Date());
        cmbJenis.setSelectedIndex(0);
        isiKategori();
        txtKeterangan.setText("");
        txtJumlah.setText("");
        tabelRincian.clearSelection();
    }

    private static JSpinner spinnerTanggal() {
        JSpinner s = new JSpinner(new SpinnerDateModel());
        s.setEditor(new JSpinner.DateEditor(s, "dd-MM-yyyy"));
        return s;
    }

    private static LocalDate keLocalDate(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
