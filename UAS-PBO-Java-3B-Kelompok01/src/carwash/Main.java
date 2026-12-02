package carwash;

import carwash.gui.CarWashGUI;
import carwash.gui.LoginForm;

import javax.swing.SwingUtilities;

/** Titik masuk aplikasi: tampilkan form login terlebih dahulu. */
public class Main {
    public static void main(String[] args) {
        CarWashGUI.aturTampilan();
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
