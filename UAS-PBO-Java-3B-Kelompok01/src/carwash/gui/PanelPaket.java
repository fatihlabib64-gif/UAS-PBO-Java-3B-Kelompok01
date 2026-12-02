package carwash.gui;

import carwash.database.*;
import carwash.logic.*;
import carwash.model.*;
import carwash.ui.Gaya;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static carwash.ui.Gaya.*;

class PanelPaket extends PanelData {
    private List<PaketCuci> daftar = new ArrayList<>();
    private int idTerpilih = 0; // 0 berarti belum ada yang dipilih

    private final DefaultTableModel model = model(
            "Kode", "Jenis", "Nama Paket", "Material", "Durasi K / S / B", "Harga K / S / B (ribu)");
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"REGULER", "HYDRAULIC", "NANO_COATING"});
    private final JTextField txtNama = new JTextField();
    private final JSpinner spnDurasi = new JSpinner(new SpinnerNumberModel(30, 10, 720, 5));
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtMaterial = new JTextField();
    private final JTextField txtDeskripsi = new JTextField();
    private final JButton btnTambah = tombol("Tambah", HIJAU);
    private final JButton btnUbah = tombol("Ubah", UTAMA);
    private final JButton btnHapus = tombol("Hapus", MERAH);
    private final JButton btnReset = tombol("Reset", SLATE);

    PanelPaket(CarWashGUI app) {
        super(app);
        JPanel kiri = kartu("Daftar Paket Layanan");
        kiri.add(tabel(tabel), BorderLayout.CENTER);
        kiri.add(label("K = Kecil (City Car)   S = Sedang (Sedan/MPV)   B = Besar (SUV/Pick-up)",
                Font.ITALIC, 12, ABU), BorderLayout.SOUTH);
        int[] lebar = {70, 105, 150, 190, 125, 170};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

        JPanel badan = new JPanel(new BorderLayout(0, 14));
        badan.setOpaque(false);
        badan.add(formulir(
                new String[] {"Kode Paket", "Jenis", "Nama Paket", "Durasi Dasar (mnt)", "Harga Dasar (Rp)", "Material", "Deskripsi"},
                new JComponent[] {txtKode, cmbJenis, txtNama, spnDurasi, txtHarga, txtMaterial, txtDeskripsi}),
                BorderLayout.NORTH);
        badan.add(label("<html>Durasi & harga dasar berlaku untuk mobil kecil. Hydraulic + biaya lift Rp15.000,"
                + " Nano Coating + cairan Rp100.000 & curing 60 mnt.</html>", Font.ITALIC, 12, ABU), BorderLayout.CENTER);
        badan.add(barisTombol(btnTambah, btnUbah, btnHapus, btnReset), BorderLayout.SOUTH);
        JPanel kanan = kartu("Data Paket Layanan");
        kanan.setPreferredSize(new Dimension(370, 0));
        kanan.add(diAtas(badan), BorderLayout.CENTER);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        // klik baris tabel, datanya masuk ke form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) isiForm(daftar.get(baris));
        });
    }

    @Override
    void muatData() {
        try {
            daftar = app.paketDAO.ambilSemua();
            app.setStatusDb(true);
        } catch (SQLException ex) {
            daftar = new ArrayList<>();
            app.setStatusDb(false);
            gagal(ex);
        }
        model.setRowCount(0);
        for (PaketCuci p : daftar) {
            model.addRow(new Object[] {p.getKode(), p.getJenis(), p.getNama(), p.getMaterial(),
                    perUkuran(p, true), perUkuran(p, false)});
        }
    }

    private String perUkuran(PaketCuci p, boolean durasi) {
        StringBuilder sb = new StringBuilder();
        for (UkuranKendaraan u : UkuranKendaraan.values()) {
            if (sb.length() > 0) sb.append(" / ");
            sb.append(durasi ? String.valueOf(p.hitungDurasi(u)) : Transaksi.rupiah(p.hitungHarga(u) / 1000).substring(2));
        }
        return durasi ? sb + " mnt" : sb.toString();
    }

    private PaketCuci bacaForm() {
        String kode = txtKode.getText().trim().toUpperCase();
        String nama = txtNama.getText().trim();
        if (kode.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan nama paket wajib diisi.");
            return null;
        }
        double harga;
        try {
            harga = Double.parseDouble(txtHarga.getText().replace(".", "").trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dasar harus berupa angka, contoh 40000.");
            return null;
        }
        return PaketCuci.buat((String) cmbJenis.getSelectedItem(), idTerpilih, kode, nama, harga,
                (Integer) spnDurasi.getValue(), txtMaterial.getText().trim(), txtDeskripsi.getText().trim());
    }

    private void tambah() {
        idTerpilih = 0;
        PaketCuci p = bacaForm();
        if (p == null) return;
        try {
            app.paketDAO.tambah(p);
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih paket di tabel terlebih dahulu.");
            return;
        }
        PaketCuci p = bacaForm();
        if (p == null) return;
        try {
            app.paketDAO.ubah(p);
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih paket di tabel terlebih dahulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus paket " + txtKode.getText() + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            app.paketDAO.hapus(idTerpilih);
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void isiForm(PaketCuci p) {
        idTerpilih = p.getId();
        txtKode.setText(p.getKode());
        cmbJenis.setSelectedItem(p.getJenis());
        txtNama.setText(p.getNama());
        spnDurasi.setValue(p.getDurasiDasar());
        txtHarga.setText(String.valueOf((long) p.getHargaDasar()));
        txtMaterial.setText(p.getMaterial());
        txtDeskripsi.setText(p.getDeskripsi());
    }

    private void reset() {
        idTerpilih = 0;
        for (JTextField f : new JTextField[] {txtKode, txtNama, txtHarga, txtMaterial, txtDeskripsi}) f.setText("");
        cmbJenis.setSelectedIndex(0);
        spnDurasi.setValue(30);
        tabel.clearSelection();
    }
}
