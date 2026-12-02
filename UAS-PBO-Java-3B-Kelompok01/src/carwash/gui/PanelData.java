package carwash.gui;

import carwash.database.*;
import carwash.logic.*;
import carwash.model.*;
import carwash.ui.Gaya;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

abstract class PanelData extends JPanel {
    protected final CarWashGUI app;

    PanelData(CarWashGUI app) {
        super(new BorderLayout(14, 0)); // tabel di tengah, form di kanan
        this.app = app;
        setBackground(Gaya.LATAR);
        setBorder(new EmptyBorder(14, 16, 14, 16));
    }

    abstract void muatData();

    protected void gagal(SQLException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }
}
