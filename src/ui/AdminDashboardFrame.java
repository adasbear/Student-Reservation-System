package ui;

import model.Computer;
import model.ComputerStatus;
import model.MaintenanceRequest;
import model.MaintenanceStatus;
import model.Reservation;
import model.User;
import service.AuthService;
import service.LabService;
import service.MaintenanceService;
import service.ReservationService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.BoxLayout;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;

// Admin view: summary counts, computers table by room, add computer,
// view all reservations, and view/update maintenance requests.
public class AdminDashboardFrame extends JFrame {
    private final AuthService authService;
    private final LabService labService;
    private final ReservationService reservationService;
    private final MaintenanceService maintenanceService;

    private final ComputerTableModel tableModel = new ComputerTableModel();
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> roomBox = new JComboBox<>(new String[]{"ALL", "Lab-A", "Lab-B", "Lab-C"});
    private final JLabel summaryLabel = UiTheme.label("", UiTheme.regular(12), UiTheme.MINT);

    public AdminDashboardFrame(User admin,
                               AuthService authService,
                               LabService labService,
                               ReservationService reservationService,
                               MaintenanceService maintenanceService) {
        this.authService = authService;
        this.labService = labService;
        this.reservationService = reservationService;
        this.maintenanceService = maintenanceService;

        setTitle("Admin Dashboard - " + admin.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 660);
        setMinimumSize(new Dimension(900, 540));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.WHITE);
        setContentPane(root);

        // Dark teal header bar: kicker, big heading, live summary line, and logout
        JButton logoutButton = UiTheme.ghostButton("Logout");
        root.add(UiTheme.header("Admin Portal", "Administrator Dashboard", summaryLabel, logoutButton),
                BorderLayout.NORTH);

        // White card with room filter, table, and admin action buttons
        UiTheme.styleTable(table);
        JScrollPane scroll = UiTheme.scroll(table);

        JPanel card = UiTheme.card(22);
        card.setLayout(new BorderLayout(0, 14));

        // Filter row: room selector and refresh
        JPanel filterPanel = UiTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.add(UiTheme.label("Room", UiTheme.medium(12), UiTheme.SUB_DARK));
        UiTheme.styleCombo(roomBox);
        roomBox.setPreferredSize(new Dimension(150, 40));
        filterPanel.add(roomBox);
        JButton refreshButton = UiTheme.secondaryButton("Refresh");
        filterPanel.add(refreshButton);

        // Action buttons, in two rows so they fit in the card
        JPanel buttonPanel = UiTheme.transparentPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        JPanel rowOne = UiTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton addButton = UiTheme.primaryButton("Add Computer");
        JButton removeButton = UiTheme.secondaryButton("Remove Computer");
        JButton statusButton = UiTheme.secondaryButton("Update Status");
        JButton editButton = UiTheme.secondaryButton("Edit Computer");
        JButton softwareButton = UiTheme.secondaryButton("Manage Software");
        rowOne.add(addButton);
        rowOne.add(removeButton);
        rowOne.add(statusButton);
        rowOne.add(editButton);
        rowOne.add(softwareButton);

        JPanel rowTwo = UiTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton reservationsButton = UiTheme.secondaryButton("View All Reservations");
        JButton maintenanceButton = UiTheme.secondaryButton("Maintenance Requests");
        JButton usersButton = UiTheme.secondaryButton("View Registered Users");
        rowTwo.add(reservationsButton);
        rowTwo.add(maintenanceButton);
        rowTwo.add(usersButton);

        buttonPanel.add(rowOne);
        buttonPanel.add(javax.swing.Box.createVerticalStrut(8));
        buttonPanel.add(rowTwo);

        card.add(filterPanel, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.WHITE);
        content.setBorder(new EmptyBorder(12, 16, 16, 16));
        content.add(card, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        root.add(UiTheme.footer("Shaggar Institute of Technology  ·  Admin Portal  ·  "
                + "Manage computers, reservations and maintenance requests."), BorderLayout.SOUTH);

        roomBox.addActionListener(e -> refresh());
        refreshButton.addActionListener(e -> refresh());
        addButton.addActionListener(e -> addComputer());
        removeButton.addActionListener(e -> removeComputer());
        statusButton.addActionListener(e -> updateComputerStatus());
        editButton.addActionListener(e -> editComputer());
        softwareButton.addActionListener(e -> manageSoftware());
        reservationsButton.addActionListener(e -> showAllReservations());
        maintenanceButton.addActionListener(e -> manageMaintenance());
        usersButton.addActionListener(e -> showAllUsers());
        logoutButton.addActionListener(e -> logout());

        refresh();
    }

    // Reload the table for the chosen room and update the summary label
    private void refresh() {
        String room = (String) roomBox.getSelectedItem();
        ArrayList<Computer> shown = new ArrayList<>();
        for (Computer pc : labService.getAllComputers()) {
            if ("ALL".equalsIgnoreCase(room) || pc.getRoom().equalsIgnoreCase(room)) {
                shown.add(pc);
            }
        }
        tableModel.setComputers(shown);

        int total = labService.getAllComputers().size();
        int available = labService.countByStatus(model.ComputerStatus.AVAILABLE);
        int reserved = labService.countByStatus(model.ComputerStatus.RESERVED);
        int failed = labService.countByStatus(model.ComputerStatus.FAILED);
        summaryLabel.setText("Total: " + total
                + "  |  Available: " + available
                + "  |  Reserved: " + reserved
                + "  |  Failed: " + failed
                + "  |  Active Bookings: " + reservationService.getActiveReservationCount()
                + "  |  Pending Issues: " + maintenanceService.getPendingCount()
                + "  |  Users: " + authService.getUserCount());
    }

    private void addComputer() {
        String id = JOptionPane.showInputDialog(this, "New Computer ID (example: PC-121):",
                "Add Computer", JOptionPane.PLAIN_MESSAGE);
        if (id == null) {
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Computer Name:",
                "Add Computer", JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }
        String room = JOptionPane.showInputDialog(this, "Room (Lab-A, Lab-B, or Lab-C):",
                "Add Computer", JOptionPane.PLAIN_MESSAGE);
        if (room == null) {
            return;
        }
        if (id.trim().isEmpty() || name.trim().isEmpty() || room.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Add Computer", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (labService.addComputer(id, name, room)) {
            JOptionPane.showMessageDialog(this, "Computer added.",
                    "Add Computer", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "A computer with that ID already exists.",
                    "Add Computer", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    private void showAllReservations() {
        ArrayList<Reservation> list = reservationService.getAllReservations();
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No reservations yet.",
                    "All Reservations", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Reservation r : list) {
            sb.append(r).append("\n");
        }
        showTextDialog("All Reservations", sb.toString());
    }

    private void manageMaintenance() {
        ArrayList<MaintenanceRequest> list = maintenanceService.getAllRequests();
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No maintenance requests.",
                    "Maintenance Requests", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (MaintenanceRequest req : list) {
            sb.append(req).append("\n");
        }
        showTextDialog("Maintenance Requests", sb.toString());

        String id = JOptionPane.showInputDialog(this,
                "Enter Request ID to update (or press Cancel to go back):",
                "Update Maintenance Request", JOptionPane.PLAIN_MESSAGE);
        if (id == null || id.trim().isEmpty()) {
            return;
        }

        String[] options = {"In Progress", "Completed"};
        String choice = (String) JOptionPane.showInputDialog(this,
                "Choose new status:",
                "Update Maintenance Request",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);
        if (choice == null) {
            return;
        }

        MaintenanceStatus newStatus = choice.equals("In Progress")
                ? MaintenanceStatus.IN_PROGRESS
                : MaintenanceStatus.COMPLETED;
        if (maintenanceService.updateStatus(id, newStatus, labService)) {
            JOptionPane.showMessageDialog(this, "Status updated.",
                    "Maintenance Requests", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not update request.",
                    "Maintenance Requests", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    private void removeComputer() {
        String id = JOptionPane.showInputDialog(this, "Computer ID to remove (example: PC-121):",
                "Remove Computer", JOptionPane.PLAIN_MESSAGE);
        if (id == null) {
            return;
        }
        if (id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a computer ID.",
                    "Remove Computer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Computer pc = labService.findById(id);
        if (pc == null) {
            JOptionPane.showMessageDialog(this, "Computer not found.",
                    "Remove Computer", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Remove " + pc.getComputerId() + " (" + pc.getName() + ") from " + pc.getRoom() + "?\n"
                        + "Active reservations for this computer will be cancelled.",
                "Remove Computer", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String removedId = pc.getComputerId();
        int cancelled = reservationService.cancelAllForComputer(removedId);
        if (labService.removeComputer(removedId)) {
            JOptionPane.showMessageDialog(this,
                    "Computer " + removedId + " removed.\nActive reservations cancelled: " + cancelled + ".",
                    "Remove Computer", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not remove that computer.",
                    "Remove Computer", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    private void updateComputerStatus() {
        String id = JOptionPane.showInputDialog(this, "Computer ID (example: PC-001):",
                "Update Status", JOptionPane.PLAIN_MESSAGE);
        if (id == null) {
            return;
        }
        if (id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a computer ID.",
                    "Update Status", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Computer pc = labService.findById(id);
        if (pc == null) {
            JOptionPane.showMessageDialog(this, "Computer not found.",
                    "Update Status", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] options = {"Available", "Reserved", "Occupied", "Maintenance"};
        String choice = (String) JOptionPane.showInputDialog(this,
                "Current status of " + pc.getComputerId() + ": " + pc.getStatus() + "\nChoose new status:",
                "Update Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);
        if (choice == null) {
            return;
        }

        ComputerStatus newStatus;
        if (choice.equals("Reserved")) {
            newStatus = ComputerStatus.RESERVED;
        } else if (choice.equals("Occupied")) {
            newStatus = ComputerStatus.OCCUPIED;
        } else if (choice.equals("Maintenance")) {
            newStatus = ComputerStatus.UNDER_MAINTENANCE;
        } else {
            newStatus = ComputerStatus.AVAILABLE;
        }

        if (labService.updateComputerStatus(pc.getComputerId(), newStatus)) {
            JOptionPane.showMessageDialog(this,
                    "Status of " + pc.getComputerId() + " changed to " + newStatus + ".",
                    "Update Status", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not update status.",
                    "Update Status", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    private void editComputer() {
        String id = JOptionPane.showInputDialog(this, "Computer ID to edit (example: PC-001):",
                "Edit Computer", JOptionPane.PLAIN_MESSAGE);
        if (id == null) {
            return;
        }
        Computer pc = labService.findById(id);
        if (pc == null) {
            JOptionPane.showMessageDialog(this, "Computer not found.",
                    "Edit Computer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = (String) JOptionPane.showInputDialog(this,
                "New name for " + pc.getComputerId() + ":",
                "Edit Computer", JOptionPane.PLAIN_MESSAGE, null, null, pc.getName());
        if (name == null) {
            return;
        }
        String room = (String) JOptionPane.showInputDialog(this,
                "New room for " + pc.getComputerId() + " (Lab-A, Lab-B, or Lab-C):",
                "Edit Computer", JOptionPane.PLAIN_MESSAGE, null, null, pc.getRoom());
        if (room == null) {
            return;
        }
        if (name.trim().isEmpty() || room.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and room cannot be empty.",
                    "Edit Computer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (labService.editComputer(pc.getComputerId(), name, room)) {
            JOptionPane.showMessageDialog(this, "Computer updated.",
                    "Edit Computer", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not update that computer.",
                    "Edit Computer", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    private void manageSoftware() {
        String id = JOptionPane.showInputDialog(this, "Computer ID (example: PC-001):",
                "Manage Software", JOptionPane.PLAIN_MESSAGE);
        if (id == null) {
            return;
        }
        Computer pc = labService.findById(id);
        if (pc == null) {
            JOptionPane.showMessageDialog(this, "Computer not found.",
                    "Manage Software", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] options = {"Add Software", "Remove Software", "Close"};
        while (true) {
            String current = pc.getInstalledSoftware().isEmpty()
                    ? "(none)" : String.join(", ", pc.getInstalledSoftware());
            int choice = JOptionPane.showOptionDialog(this,
                    "Software on " + pc.getComputerId() + ": " + current,
                    "Manage Software",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);
            if (choice == 0) {
                String sw = JOptionPane.showInputDialog(this,
                        "Software to add (example: Java):",
                        "Add Software", JOptionPane.PLAIN_MESSAGE);
                if (sw != null) {
                    if (labService.addSoftware(pc.getComputerId(), sw)) {
                        JOptionPane.showMessageDialog(this, "Software added.",
                                "Manage Software", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Software is empty or already installed.",
                                "Manage Software", JOptionPane.WARNING_MESSAGE);
                    }
                    refresh();
                }
            } else if (choice == 1) {
                String sw = JOptionPane.showInputDialog(this,
                        "Software to remove (example: Java):",
                        "Remove Software", JOptionPane.PLAIN_MESSAGE);
                if (sw != null) {
                    if (labService.removeSoftware(pc.getComputerId(), sw)) {
                        JOptionPane.showMessageDialog(this, "Software removed.",
                                "Manage Software", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "That software is not installed on this computer.",
                                "Manage Software", JOptionPane.WARNING_MESSAGE);
                    }
                    refresh();
                }
            } else {
                break;
            }
        }
    }

    private void showAllUsers() {
        ArrayList<User> users = authService.getAllUsers();
        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No registered users.",
                    "Registered Users", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (User u : users) {
            sb.append(u.getUsername()).append("  -  ").append(u.getRole())
                    .append("  -  ").append(u.isActive() ? "Active" : "Inactive").append("\n");
        }
        showTextDialog("Registered Users", sb.toString());
        manageStudentAccount();
    }

    // Admin actions for student accounts: disable, enable, delete, reset password
    private void manageStudentAccount() {
        String[] options = {"Disable Student", "Enable Student", "Delete Student", "Reset Password", "Close"};
        int choice = JOptionPane.showOptionDialog(this,
                "Choose an action for a student account:",
                "Manage Student Accounts",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);
        if (choice < 0 || choice == 4) {
            return;
        }
        String username = JOptionPane.showInputDialog(this,
                "Student username (example: student1):",
                "Manage Student Accounts", JOptionPane.PLAIN_MESSAGE);
        if (username == null || username.trim().isEmpty()) {
            return;
        }

        if (choice == 0) {
            if (authService.setStudentActive(username, false)) {
                JOptionPane.showMessageDialog(this, "Student disabled.",
                        "Manage Student Accounts", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Student not found. Admin accounts cannot be changed.",
                        "Manage Student Accounts", JOptionPane.WARNING_MESSAGE);
            }
        } else if (choice == 1) {
            if (authService.setStudentActive(username, true)) {
                JOptionPane.showMessageDialog(this, "Student enabled.",
                        "Manage Student Accounts", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Student not found. Admin accounts cannot be changed.",
                        "Manage Student Accounts", JOptionPane.WARNING_MESSAGE);
            }
        } else if (choice == 2) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Delete student account " + username.trim() + "?",
                    "Delete Student", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            if (authService.deleteStudent(username)) {
                JOptionPane.showMessageDialog(this, "Student deleted.",
                        "Manage Student Accounts", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Student not found. Admin accounts cannot be deleted.",
                        "Manage Student Accounts", JOptionPane.WARNING_MESSAGE);
            }
        } else if (choice == 3) {
            String newPassword = JOptionPane.showInputDialog(this,
                    "New password for " + username.trim() + ":",
                    "Reset Password", JOptionPane.PLAIN_MESSAGE);
            if (newPassword == null || newPassword.isEmpty()) {
                return;
            }
            if (authService.resetPassword(username, newPassword)) {
                JOptionPane.showMessageDialog(this, "Password reset.",
                        "Manage Student Accounts", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Student not found. Admin accounts cannot be changed.",
                        "Manage Student Accounts", JOptionPane.WARNING_MESSAGE);
            }
        }
        refresh();
    }

    // Show read-only text in a scrollable message dialog
    private void showTextDialog(String title, String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(UiTheme.regular(13));
        area.setForeground(UiTheme.SUB_DARK);
        area.setBackground(UiTheme.WHITE);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = UiTheme.scroll(area);
        scroll.setPreferredSize(new Dimension(620, 320));
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        dispose();
        new LoginFrame(authService, labService, reservationService, maintenanceService).setVisible(true);
    }
}
