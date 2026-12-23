package app;

import service.AuthService;
import service.LabService;
import service.MaintenanceService;
import service.ReservationService;
import ui.LoginFrame;

import javax.swing.SwingUtilities;

/**
 * Entry point for the Swing GUI version of the app.
 * The console version is still started from Main.java.
 */
public class GuiMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create the same service objects the console uses, and share them with the GUI
            AuthService authService = new AuthService();
            LabService labService = new LabService();
            ReservationService reservationService = new ReservationService();
            MaintenanceService maintenanceService = new MaintenanceService();

            LoginFrame login = new LoginFrame(authService, labService, reservationService, maintenanceService);
            login.setVisible(true);
        });
    }
}
