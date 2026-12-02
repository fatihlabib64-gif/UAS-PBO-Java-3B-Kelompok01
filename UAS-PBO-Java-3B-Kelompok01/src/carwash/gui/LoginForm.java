package carwash.gui;

import carwash.database.PenggunaDAO;
import carwash.model.Pengguna;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.sql.SQLException;

import static carwash.ui.Gaya.*;

/** Jendela login. Setelah 3x salah password aplikasi ditutup. */
public class LoginForm extends JFrame {
    private static final int MAKS_PERCOBAAN = 3;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final JTextField txtUsername = input(new JTextField(18));
    private final JPasswordField txtPassword = input(new JPasswordField(18));
    private final JCheckBox chkLihat = new JCheckBox("Tampilkan password");
    private final JButton btnMasuk = tombol("Masuk", UTAMA);
    private final JLabel lblPesan = label(" ", Font.PLAIN, 12, MERAH);
    private int percobaan = 0;

    public LoginForm() {
        super("Login - CleanRideWash");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // panel kiri: identitas aplikasi
        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setBackground(HEADER);
        kiri.setPreferredSize(new Dimension(300, 0));
        JPanel teks = new JPanel(new GridLayout(3, 1, 0, 4));
        teks.setOpaque(false);
        teks.add(label("CleanRideWash", Font.BOLD, 28, Color.WHITE));
        teks.add(label("Sistem Manajemen", Font.PLAIN, 15, new Color(0xB9DCE0)));
        teks.add(label("Pencucian Mobil", Font.PLAIN, 15, new Color(0xB9DCE0)));
        kiri.add(teks);

        // panel kanan: form login
        chkLihat.setOpaque(false);
        chkLihat.setFont(font(Font.PLAIN, 12));
        chkLihat.setForeground(ABU);
        char simbol = txtPassword.getEchoChar();
        chkLihat.addActionListener(e -> txtPassword.setEchoChar(chkLihat.isSelected() ? (char) 0 : simbol));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setOpaque(false);
        form.add(label("Masuk ke akun Anda", Font.BOLD, 20, HEADER));
        form.add(label("Gunakan akun admin atau kasir", Font.PLAIN, 13, ABU));
        form.add(Box.createVerticalStrut(4));
        form.add(label("Username", Font.BOLD, 13, TEKS));
        form.add(txtUsername);
        form.add(label("Password", Font.BOLD, 13, TEKS));
        form.add(txtPassword);
        form.add(chkLihat);
        form.add(btnMasuk);
        form.add(lblPesan);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Color.WHITE);
        kanan.setBorder(new CompoundBorder(new MatteBorder(0, 3, 0, 0, UTAMA), new EmptyBorder(30, 36, 24, 36)));
        kanan.add(form, BorderLayout.NORTH);

        add(kiri, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        pack();
        setSize(720, getHeight());
        setLocationRelativeTo(null);

        btnMasuk.addActionListener(e -> masuk());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
        txtPassword.addActionListener(e -> masuk());
        getRootPane().setDefaultButton(btnMasuk);
    }

    private void masuk() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            lblPesan.setText("Username dan password wajib diisi.");
            return;
        }
        try {
            Pengguna p = penggunaDAO.login(username, password);
            if (p == null) {
                percobaan++;
                txtPassword.setText("");
                if (percobaan >= MAKS_PERCOBAAN) {
                    JOptionPane.showMessageDialog(this, "Gagal login " + MAKS_PERCOBAAN + " kali. Aplikasi ditutup.",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
                lblPesan.setText("Username atau password salah (sisa " + (MAKS_PERCOBAAN - percobaan) + " kali).");
                return;
            }
            dispose();
            new CarWashGUI(p).setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Tidak dapat terhubung ke database:\n" + ex.getMessage()
                    + "\n\nPastikan MySQL (XAMPP) menyala dan schema.sql sudah di-import.",
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
