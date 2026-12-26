package app;

import service.AuthService;
import service.DataStore;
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
        // Load saved data if it exists, otherwise start with the default seed data
        DataStore.Data data = DataStore.load();
        if (data == null) {
            data = new DataStore.Data(new AuthService(), new LabService(),
                    new ReservationService(), new MaintenanceService());
        }
        final DataStore.Data savedData = data;
        // Save all changes when the app closes
        DataStore.installShutdownHook(savedData);

        final AuthService authService = savedData.authService;
        final LabService labService = savedData.labService;
        final ReservationService reservationService = savedData.reservationService;
        final MaintenanceService maintenanceService = savedData.maintenanceService;

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame(authService, labService, reservationService, maintenanceService);
            login.setVisible(true);
        });
    }
}
