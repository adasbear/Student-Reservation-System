package app;

import service.AuthService;
import service.DataStore;
import service.LabService;
import service.MaintenanceService;
import service.ReservationService;
import ui.ConsoleMenu;

/**
 * entry point for the Computer Lab Seat Reservation System.
 */
public class Main {
    public static void main(String[] args) {
        // Load saved data if it exists, otherwise start with the default seed data
        DataStore.Data data = DataStore.load();
        if (data == null) {
            data = new DataStore.Data(new AuthService(), new LabService(),
                    new ReservationService(), new MaintenanceService());
        }
        // Save all changes when the app closes
        DataStore.installShutdownHook(data);

        ConsoleMenu menu = new ConsoleMenu(data.authService, data.labService,
                data.reservationService, data.maintenanceService);
        menu.start();
    }
}
