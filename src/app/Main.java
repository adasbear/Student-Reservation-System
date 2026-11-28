package app;

import service.AuthService;
import service.LabService;
import service.MaintenanceService;
import service.ReservationService;
import ui.ConsoleMenu;

/**
 * entry point for the Computer Lab Seat Reservation System.
 */
public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        LabService labService = new LabService();
        ReservationService reservationService = new ReservationService();
        MaintenanceService maintenanceService = new MaintenanceService();

        ConsoleMenu menu = new ConsoleMenu(authService, labService, reservationService, maintenanceService);
        menu.start();
    }
}
