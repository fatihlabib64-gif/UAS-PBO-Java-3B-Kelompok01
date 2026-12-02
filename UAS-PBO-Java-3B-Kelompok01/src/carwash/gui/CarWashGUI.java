package carwash.gui;

import carwash.database.*;
import carwash.logic.*;
import carwash.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static carwash.ui.Gaya.*;

/** Jendela utama, dibuka setelah login berhasil. */
public class CarWashGUI extends JFrame {
    // dipakai bersama oleh semua menu
    final AntreanManager manager = new AntreanManager();
    final TransaksiDAO transaksiDAO = new TransaksiDAO();
    final PaketDAO paketDAO = new PaketDAO();
    final WasherDAO washerDAO = new WasherDAO();
    final KeuanganDAO keuanganDAO = new KeuanganDAO();
    final Pengguna pengguna; // yang sedang login

    private static final DateTimeFormatter JAM =
            DateTimeFormatter.ofPattern("EEEE, d MMM yyyy   HH:mm:ss", Locale.forLanguageTag("id-ID"));
    private final JLabel lblJam = label(" ", Font.BOLD, 14, Color.WHITE);
    private final JLabel lblDb = label(" ", Font.BOLD, 13, AKSEN);
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JPanel menu = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
    private final ButtonGroup grupMenu = new ButtonGroup();
    private final Timer timerJam;

    public CarWashGUI(Pengguna pengguna) {
        super("CleanRideWash - Sistem Manajemen Pencucian Mobil");
        this.pengguna = pengguna;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 760);
        setLocationRelativeTo(null);

        JPanel judul = new JPanel(new GridLayout(2, 1));
        judul.setOpaque(false);
        judul.add(label("CleanRideWash", Font.BOLD, 26, Color.WHITE));
        judul.add(label("Sistem manajemen antrean, washer, paket layanan, riwayat, dan keuangan",
                Font.PLAIN, 13, new Color(0xB9DCE0)));

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        lblJam.setHorizontalAlignment(SwingConstants.RIGHT);
        lblDb.setHorizontalAlignment(SwingConstants.RIGHT);
        info.add(lblJam);
        info.add(lblDb);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER);
        header.setBorder(new EmptyBorder(14, 22, 12, 22));
        header.add(judul, BorderLayout.WEST);
        header.add(info, BorderLayout.EAST);

        menu.setOpaque(false);

        // nama pengguna + tombol keluar di kanan baris menu
        JPanel akun = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        akun.setOpaque(false);
        akun.add(label(pengguna.getNamaLengkap() + "  (" + pengguna.getRole() + ")", Font.BOLD, 13, Color.WHITE));
        JButton btnKeluar = tombol("Keluar", MERAH);
        btnKeluar.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnKeluar.addActionListener(e -> logout());
        akun.add(btnKeluar);

        JPanel barisMenu = new JPanel(new BorderLayout());
        barisMenu.setBackground(HEADER);
        barisMenu.setBorder(new EmptyBorder(0, 18, 0, 18));
        barisMenu.add(menu, BorderLayout.WEST);
        barisMenu.add(akun, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(header, BorderLayout.NORTH);
        atas.add(barisMenu, BorderLayout.SOUTH);

        // hak akses: KASIR hanya antrean & riwayat
        tambahMenu("Antrean Cuci", new PanelAntrean(this));
        if (pengguna.isAdmin()) {
            tambahMenu("Paket Layanan", new PanelPaket(this));
            tambahMenu("Washer / Teknisi", new PanelWasher(this));
        }
        tambahMenu("Riwayat Pelanggan", new PanelRiwayat(this));
        if (pengguna.isAdmin()) tambahMenu("Keuangan", new PanelKeuangan(this));

        add(atas, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);

        // jam
        timerJam = new Timer(1000, e -> lblJam.setText(LocalDateTime.now().format(JAM)));
        timerJam.start();
        ((AbstractButton) menu.getComponent(0)).doClick(); // buka menu pertama
    }

    private void tambahMenu(String nama, PanelData panel) {
        isi.add(panel, nama);
        JToggleButton b = new JToggleButton(nama);
        b.setFont(font(Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 22, 10, 22));
        b.setBackground(HEADER);
        b.setForeground(new Color(0xB9DCE0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            kartu.show(isi, nama); // perpindahan panel
            panel.muatData();
        });
        b.addItemListener(e -> { // warna menu yang aktif
            b.setBackground(b.isSelected() ? LATAR : HEADER);
            b.setForeground(b.isSelected() ? UTAMA : new Color(0xB9DCE0));
        });
        grupMenu.add(b);
        menu.add(b);
    }

    private void logout() {
        int jawab = JOptionPane.showConfirmDialog(this, "Keluar dari akun " + pengguna.getUsername() + "?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;
        timerJam.stop();
        dispose();
        new LoginForm().setVisible(true);
    }

    void setStatusDb(boolean terhubung) {
        lblDb.setText(terhubung ? "●  Database terhubung" : "●  Database tidak terhubung");
        lblDb.setForeground(terhubung ? AKSEN : new Color(0xFF9A9A));
    }

    /** Pengaturan tampilan Swing; dipanggil sekali sebelum jendela pertama dibuat. */
    public static void aturTampilan() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("ToggleButton.select", LATAR);
    }

    public static void main(String[] args) {
        aturTampilan();
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
