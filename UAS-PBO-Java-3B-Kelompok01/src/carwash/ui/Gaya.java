package carwash.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public final class Gaya {
    private Gaya() { }

    public static final Color HEADER = new Color(0x0F3D4C);
    public static final Color UTAMA  = new Color(0x0E7C86);
    public static final Color AKSEN  = new Color(0x5FC9C2);
    public static final Color LATAR  = new Color(0xEEF3F6);
    public static final Color ZEBRA  = new Color(0xF5F9FA);
    public static final Color PILIH  = new Color(0xD5EFEC);
    public static final Color GARIS  = new Color(0xD3DEE4);
    public static final Color TEKS   = new Color(0x1E2B37);
    public static final Color ABU    = new Color(0x667786);
    public static final Color HIJAU  = new Color(0x2E9A5A);
    public static final Color BIRU   = new Color(0x2563C9);
    public static final Color ORANYE = new Color(0xB26A00);
    public static final Color MERAH  = new Color(0xCF4747);
    public static final Color SLATE  = new Color(0x6B7A8C);
    public static final String FONT  = "Segoe UI";

    public static Font font(int gaya, int ukuran) {
        return new Font(FONT, gaya, ukuran);
    }

    public static JLabel label(String teks, int gaya, int ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    public static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(warna.darker()); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(warna); }
        });
        return b;
    }

    public static <T extends JComponent> T input(T c) {
        Border biasa = new CompoundBorder(new LineBorder(GARIS), new EmptyBorder(5, 8, 5, 8));
        Border fokus = new CompoundBorder(new LineBorder(UTAMA, 2), new EmptyBorder(4, 7, 4, 7));
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        c.setForeground(TEKS);
        if (c instanceof JTextField) {
            c.setBorder(biasa);
            c.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { c.setBorder(fokus); }
                @Override public void focusLost(FocusEvent e)   { c.setBorder(biasa); }
            });
        }
        return c;
    }

    public static JPanel kartu(String judul) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new MatteBorder(3, 1, 1, 1, UTAMA), new EmptyBorder(12, 16, 16, 16)));
        p.add(label(judul, Font.BOLD, 16, HEADER), BorderLayout.NORTH);
        return p;
    }

    public static JPanel diAtas(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    public static JPanel formulir(String[] label, JComponent[] input) {
        JPanel p = new JPanel(new GridLayout(label.length, 2, 10, 10));
        p.setOpaque(false);
        for (int i = 0; i < label.length; i++) {
            p.add(label(label[i], Font.PLAIN, 14, TEKS));
            p.add(input(input[i]));
        }
        return p;
    }

    public static JPanel barisTombol(JButton... tombol) {
        JPanel p = new JPanel(new GridLayout(0, 2, 10, 10));
        p.setOpaque(false);
        for (JButton b : tombol) p.add(b);
        return p;
    }

    public static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JScrollPane tabel(JTable t) {
        t.setRowHeight(32);
        t.setFont(font(Font.PLAIN, 13));
        t.setForeground(TEKS);
        t.setGridColor(GARIS);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(PILIH);
        t.setSelectionForeground(TEKS);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(HEADER);
                setForeground(Color.WHITE);
                setFont(font(Font.BOLD, 13));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, s, false, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!s) setBackground(r % 2 == 0 ? Color.WHITE : ZEBRA);
                Color warna = warnaStatus(String.valueOf(v));
                setForeground(warna == null ? TEKS : warna);
                setFont(font(warna == null ? Font.PLAIN : Font.BOLD, 13));
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static Color warnaStatus(String s) {
        switch (s) {
            case "Selesai": case "TERSEDIA": return HIJAU;
            case "Dicuci":  case "BERTUGAS": return BIRU;
            case "Menunggu":                 return ORANYE;
            case "LIBUR":                    return ABU;
            case "PEMASUKAN":                return HIJAU;
            case "PENGELUARAN":              return MERAH;
            default:                         return null;
        }
    }

    /** Kotak angka ringkasan: judul kecil di atas, nilai besar di bawah. */
    public static JPanel kotakAngka(String judul, JLabel nilai, Color warna) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new MatteBorder(0, 4, 0, 0, warna),
                new CompoundBorder(new MatteBorder(1, 0, 1, 1, GARIS), new EmptyBorder(8, 12, 8, 12))));
        p.add(label(judul, Font.PLAIN, 12, ABU));
        nilai.setFont(font(Font.BOLD, 18));
        nilai.setForeground(warna);
        p.add(nilai);
        return p;
    }

    public static String durasi(int menit) {
        if (menit < 60) return menit + " mnt";
        return menit / 60 + " j" + (menit % 60 == 0 ? "" : " " + menit % 60 + " mnt");
    }
}
