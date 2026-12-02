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

class PanelWasher extends PanelData {
    private List<Washer> daftar = new ArrayList<>();
    private int idTerpilih = 0;

    private final DefaultTableModel model = model("ID", "Nama", "Spesialisasi", "No. HP", "Status", "Sedang Mencuci");
    private final JTable tabel = new JTable(model);

    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbSpesialisasi = new JComboBox<>(new String[] {"CUCI", "DETAILER"});
    private final JTextField txtHp = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[] {"TERSEDIA", "BERTUGAS", "LIBUR"});
    private final JButton btnTambah = tombol("Tambah", HIJAU);
    private final JButton btnUbah = tombol("Ubah", UTAMA);
    private final JButton btnHapus = tombol("Hapus", MERAH);
    private final JButton btnReset = tombol("Reset", SLATE);

    PanelWasher(CarWashGUI app) {
        super(app);
        JPanel kiri = kartu("Daftar Washer / Teknisi");
        kiri.add(tabel(tabel), BorderLayout.CENTER);
        int[] lebar = {40, 160, 110, 130, 100, 260};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

        JPanel badan = new JPanel(new BorderLayout(0, 14));
        badan.setOpaque(false);
        badan.add(formulir(new String[] {"Nama", "Spesialisasi", "No. HP", "Status"},
                new JComponent[] {txtNama, cmbSpesialisasi, txtHp, cmbStatus}), BorderLayout.NORTH);
        badan.add(label("<html>DETAILER dapat menangani semua paket, termasuk Nano Coating.<br>"
                + "CUCI hanya Reguler & Hydraulic.<br>Washer berstatus LIBUR tidak akan diberi tugas.</html>",
                Font.ITALIC, 12, ABU), BorderLayout.CENTER);
        badan.add(barisTombol(btnTambah, btnUbah, btnHapus, btnReset), BorderLayout.SOUTH);
        JPanel kanan = kartu("Data Washer / Teknisi");
        kanan.setPreferredSize(new Dimension(370, 0));
        kanan.add(diAtas(badan), BorderLayout.CENTER);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) isiForm(daftar.get(baris));
        });
    }

    @Override
    void muatData() {
        try {
            daftar = app.washerDAO.ambilSemua();
            app.manager.muatPaket(app.paketDAO.ambilSemua());
            app.manager.muatUlang(app.transaksiDAO.ambilAntreanHariIni(app.manager));
            app.setStatusDb(true);
        } catch (SQLException ex) {
            daftar = new ArrayList<>();
            app.setStatusDb(false);
            gagal(ex);
        }
        model.setRowCount(0);
        for (Washer w : daftar) {
            model.addRow(new Object[] {w.getId(), w.getNama(), w.getSpesialisasi(), w.getNoHp(), w.getStatus(),
                    sedangMencuci(w)});
        }
    }

    private String sedangMencuci(Washer w) {
        for (Transaksi t : app.manager.getAntrean()) {
            if (t.getStatus() == Transaksi.Status.DICUCI && t.getWasher() != null && t.getWasher().getId() == w.getId()) {
                return t.getKendaraan().getPlatNomor() + "  (" + t.getPaket().getNama() + ")";
            }
        }
        return "-";
    }

    private void simpan(boolean ubah) {
        if (ubah && idTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih washer di tabel terlebih dahulu.");
            return;
        }
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama washer wajib diisi.");
            return;
        }
        Washer w = new Washer(ubah ? idTerpilih : 0, nama, (String) cmbSpesialisasi.getSelectedItem(),
                txtHp.getText().trim(), (String) cmbStatus.getSelectedItem());
        try {
            if (ubah) app.washerDAO.ubah(w);
            else app.washerDAO.tambah(w);
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih washer di tabel terlebih dahulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus washer " + txtNama.getText() + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            app.washerDAO.hapus(idTerpilih);
            muatData();
            reset();
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void isiForm(Washer w) {
        idTerpilih = w.getId();
        txtNama.setText(w.getNama());
        cmbSpesialisasi.setSelectedItem(w.getSpesialisasi());
        txtHp.setText(w.getNoHp());
        cmbStatus.setSelectedItem(w.getStatus());
    }

    private void reset() {
        idTerpilih = 0;
        txtNama.setText("");
        txtHp.setText("");
        cmbSpesialisasi.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
