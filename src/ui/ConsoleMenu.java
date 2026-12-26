package ui;

import model.Computer;
import model.ComputerStatus;
import model.MaintenanceRequest;
import model.MaintenanceStatus;
import model.Reservation;
import model.User;
import model.UserRole;
import service.AuthService;
import service.LabService;
import service.MaintenanceService;
import service.ReservationService;

import java.util.ArrayList;
import java.util.Scanner;

// Handles all terminal menus and user input
public class ConsoleMenu {
    private Scanner scanner = new Scanner(System.in);
    private AuthService authService;
    private LabService labService;
    private ReservationService reservationService;
    private MaintenanceService maintenanceService;

    public ConsoleMenu(AuthService authService,
                       LabService labService,
                       ReservationService reservationService,
                       MaintenanceService maintenanceService) {
        this.authService = authService;
        this.labService = labService;
        this.reservationService = reservationService;
        this.maintenanceService = maintenanceService;
    }

    public void start() {
        while (true) {
            System.out.println("\n==========================================");
            System.out.println("  COMPUTER LAB SEAT RESERVATION SYSTEM");
            System.out.println("            Biotech Group 6");
            System.out.println("==========================================");
            System.out.println("1. Login as Student  (demo: student1 / 1234)");
            System.out.println("2. Login as Admin    (demo: admin1 / admin123)");
            System.out.println("3. Register New Student");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                loginFlow(UserRole.STUDENT);
            } else if (choice.equals("2")) {
                loginFlow(UserRole.ADMIN);
            } else if (choice.equals("3")) {
                registerFlow();
            } else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void loginFlow(UserRole role) {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password, role);
        if (user == null) {
            System.out.println(authService.getLastLoginMessage());
            return;
        }

        System.out.println("\nWelcome, " + user.getFullName() + "!");
        System.out.println(user.getRoleDescription());

        if (user.getRole() == UserRole.ADMIN) {
            adminMenu();
        } else {
            studentMenu(user);
        }
    }

    private void registerFlow() {
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("Department: ");
        String dept = scanner.nextLine();

        boolean ok = authService.registerStudent(username, password, fullName, dept);
        if (ok) {
            System.out.println("Account created! You can now log in.");
        } else {
            System.out.println("Username already exists.");
        }
    }

    private void studentMenu(User student) {
        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. View Available Computers");
            System.out.println("2. Reserve a Computer");
            System.out.println("3. Cancel a Reservation");
            System.out.println("4. Report a Failed Computer");
            System.out.println("5. Search Computers by Software");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                showAvailableComputers();
            } else if (choice.equals("2")) {
                reserveComputerFlow(student);
            } else if (choice.equals("3")) {
                cancelReservationFlow(student);
            } else if (choice.equals("4")) {
                reportFailedFlow(student);
            } else if (choice.equals("5")) {
                searchSoftwareFlow();
            } else if (choice.equals("0")) {
                System.out.println("Logged out.");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void adminMenu() {
        while (true) {
            int total = labService.getAllComputers().size();
            int available = labService.countByStatus(ComputerStatus.AVAILABLE);
            int reserved = labService.countByStatus(ComputerStatus.RESERVED);
            int failed = labService.countByStatus(ComputerStatus.FAILED);

            System.out.println("\n--- Admin Menu ---");
            System.out.println("Lab Summary -> Total: " + total
                    + " | Available: " + available
                    + " | Reserved: " + reserved
                    + " | Failed: " + failed
                    + " | Active Bookings: " + reservationService.getActiveReservationCount()
                    + " | Pending Issues: " + maintenanceService.getPendingCount()
                    + " | Users: " + authService.getUserCount());
            System.out.println("1. View All Computers");
            System.out.println("2. Add a Computer");
            System.out.println("3. View All Reservations");
            System.out.println("4. View & Update Maintenance Requests");
            System.out.println("5. Remove Computer");
            System.out.println("6. Update Computer Status");
            System.out.println("7. View Registered Users");
            System.out.println("8. Edit Computer");
            System.out.println("9. Manage Software");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                showAllComputers();
            } else if (choice.equals("2")) {
                addComputerFlow();
            } else if (choice.equals("3")) {
                showAllReservations();
            } else if (choice.equals("4")) {
                manageMaintenanceFlow();
            } else if (choice.equals("5")) {
                removeComputerFlow();
            } else if (choice.equals("6")) {
                updateComputerStatusFlow();
            } else if (choice.equals("7")) {
                showAllUsers();
            } else if (choice.equals("8")) {
                editComputerFlow();
            } else if (choice.equals("9")) {
                manageSoftwareFlow();
            } else if (choice.equals("0")) {
                System.out.println("Admin logged out.");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void showAvailableComputers() {
        ArrayList<Computer> list = labService.getAvailableComputers();
        System.out.println("\n--- Available Computers (" + list.size() + ") ---");
        int limit = Math.min(list.size(), 20);
        for (int i = 0; i < limit; i++) {
            System.out.println(list.get(i));
        }
        if (list.size() > limit) {
            System.out.println("... showing first 20 of " + list.size() + " available computers.");
        }
    }

    private void searchSoftwareFlow() {
        System.out.print("Enter software name (example: Java, Python, MATLAB, MS Office): ");
        String software = scanner.nextLine();
        ArrayList<Computer> matches = labService.searchBySoftware(software);
        System.out.println("\n--- Available Computers with " + software.trim() + " (" + matches.size() + ") ---");
        int limit = Math.min(matches.size(), 20);
        for (int i = 0; i < limit; i++) {
            System.out.println(matches.get(i));
        }
        if (matches.size() > limit) {
            System.out.println("... showing first 20 of " + matches.size() + " matching computers.");
        }
    }

    private void showAllComputers() {
        System.out.print("Enter room (Lab-A, Lab-B, Lab-C, or ALL): ");
        String room = scanner.nextLine().trim();
        ArrayList<Computer> all = labService.getAllComputers();
        for (Computer pc : all) {
            if (room.equalsIgnoreCase("ALL") || pc.getRoom().equalsIgnoreCase(room)) {
                System.out.println(pc);
            }
        }
    }

    private void reserveComputerFlow(User student) {
        System.out.print("Enter Computer ID (example: PC-001): ");
        String id = scanner.nextLine();
        Computer pc = labService.findById(id);

        System.out.print("Enter Time Slot as start-end (example: 09:00-11:00): ");
        String slot = scanner.nextLine();

        String message = reservationService.reserveComputer(pc, student.getUsername(), slot);
        System.out.println(message);
    }

    private void cancelReservationFlow(User student) {
        ArrayList<Reservation> mine = reservationService.getReservationsForStudent(student.getUsername());
        if (mine.isEmpty()) {
            System.out.println("You have no active reservations.");
            return;
        }
        System.out.println("\n--- Your Active Reservations ---");
        for (Reservation r : mine) {
            System.out.println(r);
        }
        System.out.print("Enter Reservation ID to cancel (example: RES-1): ");
        String resId = scanner.nextLine();

        boolean cancelled = reservationService.cancelReservation(resId, student.getUsername(), labService);
        if (cancelled) {
            System.out.println("Reservation cancelled.");
        } else {
            System.out.println("Could not find that reservation.");
        }
    }

    private void reportFailedFlow(User student) {
        System.out.print("Enter Computer ID (example: PC-005): ");
        String id = scanner.nextLine();
        Computer pc = labService.findById(id);
        if (pc == null) {
            System.out.println("Computer not found.");
            return;
        }
        String issue = "";
        while (issue.trim().isEmpty()) {
            System.out.print("Describe the problem: ");
            issue = scanner.nextLine();
            if (issue.trim().isEmpty()) {
                System.out.println("Please describe the problem.");
            }
        }

        MaintenanceRequest req = maintenanceService.reportIssue(pc, student.getUsername(), issue);
        if (req == null) {
            System.out.println("Could not save the report.");
            return;
        }
        System.out.println("Report saved: " + req);
    }

    private void addComputerFlow() {
        System.out.print("New Computer ID (example: PC-121): ");
        String id = scanner.nextLine();
        System.out.print("Computer Name: ");
        String name = scanner.nextLine();
        System.out.print("Room (Lab-A, Lab-B, or Lab-C): ");
        String room = scanner.nextLine();

        if (labService.addComputer(id, name, room)) {
            System.out.println("Computer added.");
        } else {
            System.out.println("A computer with that ID already exists.");
        }
    }

    private void showAllReservations() {
        ArrayList<Reservation> list = reservationService.getAllReservations();
        if (list.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        System.out.println("\n--- All Reservations ---");
        for (Reservation r : list) {
            System.out.println(r);
        }
    }

    private void removeComputerFlow() {
        Computer pc = chooseComputer();
        if (pc == null) {
            return;
        }
        System.out.print("Remove " + pc.getComputerId() + " (" + pc.getName() + ") from " + pc.getRoom()
                + "? This cannot be undone. Active reservations will be cancelled. (yes/no): ");
        String answer = scanner.nextLine().trim();
        if (!answer.equalsIgnoreCase("yes") && !answer.equalsIgnoreCase("y")) {
            System.out.println("Remove cancelled.");
            return;
        }
        int cancelled = reservationService.cancelAllForComputer(pc.getComputerId());
        if (labService.removeComputer(pc.getComputerId())) {
            System.out.println("Computer " + pc.getComputerId() + " removed. Active reservations cancelled: " + cancelled + ".");
        } else {
            System.out.println("Could not remove that computer.");
        }
    }

    private void updateComputerStatusFlow() {
        ArrayList<Computer> all = labService.getAllComputers();
        System.out.println("\n--- Computers (" + all.size() + ") ---");
        for (int i = 0; i < all.size(); i++) {
            System.out.println((i + 1) + ". " + all.get(i));
        }
        System.out.print("Choose a computer number (0 to go back): ");
        int pcNumber = readNumber(scanner.nextLine());
        if (pcNumber == 0) {
            return;
        }
        if (pcNumber < 1 || pcNumber > all.size()) {
            System.out.println("Invalid choice.");
            return;
        }
        Computer pc = all.get(pcNumber - 1);

        ComputerStatus[] statuses = ComputerStatus.values();
        System.out.println("Current status of " + pc.getComputerId() + ": " + pc.getStatus());
        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }
        System.out.print("Choose a status number (0 to go back): ");
        int statusNumber = readNumber(scanner.nextLine());
        if (statusNumber == 0) {
            return;
        }
        if (statusNumber < 1 || statusNumber > statuses.length) {
            System.out.println("Invalid status choice.");
            return;
        }
        ComputerStatus newStatus = statuses[statusNumber - 1];

        if (labService.updateComputerStatus(pc.getComputerId(), newStatus)) {
            System.out.println("Status of " + pc.getComputerId() + " updated to " + newStatus + ".");
        } else {
            System.out.println("Could not update status.");
        }
    }

    private int readNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private Computer chooseComputer() {
        ArrayList<Computer> all = labService.getAllComputers();
        System.out.println("\n--- Computers (" + all.size() + ") ---");
        for (int i = 0; i < all.size(); i++) {
            System.out.println((i + 1) + ". " + all.get(i));
        }
        System.out.print("Choose a computer number (0 to go back): ");
        int pcNumber = readNumber(scanner.nextLine());
        if (pcNumber == 0) {
            return null;
        }
        if (pcNumber < 1 || pcNumber > all.size()) {
            System.out.println("Invalid choice.");
            return null;
        }
        return all.get(pcNumber - 1);
    }

    private void editComputerFlow() {
        Computer pc = chooseComputer();
        if (pc == null) {
            return;
        }
        System.out.println("Current name: " + pc.getName() + " | Current room: " + pc.getRoom());
        System.out.print("New Name (Enter to keep " + pc.getName() + "): ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) {
            name = pc.getName();
        }
        System.out.print("New Room (Lab-A, Lab-B, or Lab-C; Enter to keep " + pc.getRoom() + "): ");
        String room = scanner.nextLine();
        if (room.trim().isEmpty()) {
            room = pc.getRoom();
        }
        if (labService.editComputer(pc.getComputerId(), name, room)) {
            System.out.println("Computer updated.");
        } else {
            System.out.println("Name and room cannot be empty.");
        }
    }

    private void manageSoftwareFlow() {
        System.out.print("Enter Computer ID (example: PC-001): ");
        String id = scanner.nextLine().trim();
        Computer pc = labService.findById(id);
        if (pc == null) {
            System.out.println("Computer not found.");
            return;
        }
        while (true) {
            System.out.println("\nSoftware on " + pc.getComputerId() + ": " + pc.getInstalledSoftware());
            System.out.println("1. Add Software   2. Remove Software   0. Back");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                System.out.print("Software to add (example: Java): ");
                String sw = scanner.nextLine();
                if (labService.addSoftware(pc.getComputerId(), sw)) {
                    System.out.println("Software added.");
                } else {
                    System.out.println("Software is empty or already installed.");
                }
            } else if (choice.equals("2")) {
                System.out.print("Software to remove (example: Java): ");
                String sw = scanner.nextLine();
                if (labService.removeSoftware(pc.getComputerId(), sw)) {
                    System.out.println("Software removed.");
                } else {
                    System.out.println("That software is not installed on this computer.");
                }
            } else if (choice.equals("0")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void showAllUsers() {
        ArrayList<User> users = authService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No registered users.");
            return;
        }
        System.out.println("\n--- Registered Users (" + users.size() + ") ---");
        for (User u : users) {
            System.out.println(u.getUsername() + " | " + u.getRole() + " | "
                    + (u.isActive() ? "Active" : "Inactive"));
        }

        System.out.println("\n1. Disable Student   2. Enable Student   3. Delete Student   4. Reset Password   0. Back");
        System.out.print("Choose an action: ");
        String action = scanner.nextLine().trim();
        if (action.equals("0") || action.isEmpty()) {
            return;
        }
        System.out.print("Student username (example: student1): ");
        String username = scanner.nextLine().trim();

        if (action.equals("1")) {
            if (authService.setStudentActive(username, false)) {
                System.out.println("Student disabled.");
            } else {
                System.out.println("Student not found. Admin accounts cannot be changed.");
            }
        } else if (action.equals("2")) {
            if (authService.setStudentActive(username, true)) {
                System.out.println("Student enabled.");
            } else {
                System.out.println("Student not found. Admin accounts cannot be changed.");
            }
        } else if (action.equals("3")) {
            if (authService.deleteStudent(username)) {
                System.out.println("Student deleted.");
            } else {
                System.out.println("Student not found. Admin accounts cannot be deleted.");
            }
        } else if (action.equals("4")) {
            System.out.print("New password: ");
            String newPassword = scanner.nextLine();
            if (authService.resetPassword(username, newPassword)) {
                System.out.println("Password reset.");
            } else {
                System.out.println("Student not found or password is empty.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void manageMaintenanceFlow() {
        ArrayList<MaintenanceRequest> list = maintenanceService.getAllRequests();
        if (list.isEmpty()) {
            System.out.println("No maintenance requests.");
            return;
        }
        System.out.println("\n--- Maintenance Requests ---");
        for (MaintenanceRequest req : list) {
            System.out.println(req);
        }
        System.out.print("Enter Request ID to update (or press Enter to go back): ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) {
            return;
        }
        System.out.println("1. In Progress   2. Completed");
        String statusChoice = scanner.nextLine().trim();

        MaintenanceStatus newStatus = null;
        if (statusChoice.equals("1")) {
            newStatus = MaintenanceStatus.IN_PROGRESS;
        } else if (statusChoice.equals("2")) {
            newStatus = MaintenanceStatus.COMPLETED;
        }

        if (newStatus != null && maintenanceService.updateStatus(id, newStatus, labService)) {
            System.out.println("Status updated.");
        } else {
            System.out.println("Could not update request.");
        }
    }
}
