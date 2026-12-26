package ui;

import model.Computer;
import model.MaintenanceRequest;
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
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

// Student view: shows computers in a table, search by software,
// reserve, cancel, and report a problem. All actions call the services.
public class StudentDashboardFrame extends JFrame {
    private final User student;
    private final AuthService authService;
    private final LabService labService;
    private final ReservationService reservationService;
    private final MaintenanceService maintenanceService;

    private final ComputerTableModel tableModel = new ComputerTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = UiTheme.textField(16);
    private String lastQuery = ""; // empty means "show available computers"
    private static final String[] TIME_OPTIONS = buildTimeOptions();

    private static String[] buildTimeOptions() {
        String[] times = new String[21];
        int index = 0;
        for (int minutes = 8 * 60; minutes <= 18 * 60; minutes += 30) {
            times[index++] = String.format("%02d:%02d", minutes / 60, minutes % 60);
        }
        return times;
    }

    public StudentDashboardFrame(User student,
                                 AuthService authService,
                                 LabService labService,
                                 ReservationService reservationService,
                                 MaintenanceService maintenanceService) {
        this.student = student;
        this.authService = authService;
        this.labService = labService;
        this.reservationService = reservationService;
        this.maintenanceService = maintenanceService;

        setTitle("Student Dashboard - " + student.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setMinimumSize(new Dimension(860, 520));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.WHITE);
        setContentPane(root);

        // Dark teal header bar: kicker, big heading, welcome line, and logout on the right
        JButton logoutButton = UiTheme.ghostButton("Logout");
        JLabel welcome = UiTheme.label("Welcome, " + student.getFullName()
                + " (" + student.getUsername() + ")", UiTheme.regular(13), UiTheme.MINT);
        root.add(UiTheme.header("Student Portal", "Computer Lab", welcome, logoutButton),
                BorderLayout.NORTH);

        // White card with search row, table, and action buttons
        UiTheme.styleTable(table);
        JScrollPane scroll = UiTheme.scroll(table);

        JPanel card = UiTheme.card(22);
        card.setLayout(new BorderLayout(0, 14));

        // Search row
        JPanel searchPanel = UiTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.add(UiTheme.label("Search by software", UiTheme.medium(12), UiTheme.SUB_DARK));
        searchField.setPreferredSize(new Dimension(220, 40));
        searchPanel.add(searchField);
        JButton searchButton = UiTheme.primaryButton("Search");
        JButton showAvailableButton = UiTheme.secondaryButton("Show Available");
        searchPanel.add(searchButton);
        searchPanel.add(showAvailableButton);

        // Action buttons
        JPanel buttonPanel = UiTheme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton reserveButton = UiTheme.primaryButton("Reserve Selected");
        JButton cancelButton = UiTheme.secondaryButton("Cancel Reservation");
        JButton reportButton = UiTheme.secondaryButton("Report Problem");
        buttonPanel.add(reserveButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(reportButton);

        card.add(searchPanel, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.WHITE);
        content.setBorder(new EmptyBorder(12, 16, 16, 16));
        content.add(card, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        root.add(UiTheme.footer("Shaggar Institute of Technology  ·  Student Portal  ·  "
                + "Select a computer to reserve it or report a problem."), BorderLayout.SOUTH);

        searchButton.addActionListener(e -> {
            lastQuery = searchField.getText().trim();
            refreshTable();
        });
        showAvailableButton.addActionListener(e -> {
            searchField.setText("");
            lastQuery = "";
            refreshTable();
        });
        reserveButton.addActionListener(e -> reserveSelected());
        cancelButton.addActionListener(e -> cancelReservation());
        reportButton.addActionListener(e -> reportProblem());
        logoutButton.addActionListener(e -> logout());

        refreshTable();
    }

    // Reload the table from LabService, using the last search text
    private void refreshTable() {
        if (lastQuery.isEmpty()) {
            tableModel.setComputers(labService.getAvailableComputers());
        } else {
            tableModel.setComputers(labService.searchBySoftware(lastQuery));
        }
    }

    // Get the selected computer, or show a warning if none is selected
    private Computer getSelectedComputer() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a computer from the table first.",
                    "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return tableModel.getComputerAt(row);
    }

    private void reserveSelected() {
        Computer pc = getSelectedComputer();
        if (pc == null) {
            return;
        }
        JComboBox<String> startBox = new JComboBox<>(TIME_OPTIONS);
        JComboBox<String> endBox = new JComboBox<>(TIME_OPTIONS);
        UiTheme.styleCombo(startBox);
        UiTheme.styleCombo(endBox);
        startBox.setSelectedItem("09:00");
        endBox.setSelectedItem("10:00");
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.add(UiTheme.label("Start time", UiTheme.medium(12), UiTheme.SUB_DARK));
        panel.add(startBox);
        panel.add(UiTheme.label("End time", UiTheme.medium(12), UiTheme.SUB_DARK));
        panel.add(endBox);
        int answer = JOptionPane.showConfirmDialog(this, panel,
                "Reserve " + pc.getComputerId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        if (endBox.getSelectedIndex() <= startBox.getSelectedIndex()) {
            JOptionPane.showMessageDialog(this, "End time must be after start time.",
                    "Reserve", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String slot = startBox.getSelectedItem() + "-" + endBox.getSelectedItem();
        String message = reservationService.reserveComputer(pc, student.getUsername(), slot);
        JOptionPane.showMessageDialog(this, message, "Reservation", JOptionPane.INFORMATION_MESSAGE);
        refreshTable();
    }

    private void cancelReservation() {
        java.util.ArrayList<Reservation> mine =
                reservationService.getReservationsForStudent(student.getUsername());
        if (mine.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You have no active reservations.",
                    "Cancel Reservation", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Object choice = JOptionPane.showInputDialog(this,
                "Select a reservation to cancel:",
                "Cancel Reservation",
                JOptionPane.PLAIN_MESSAGE,
                null,
                mine.toArray(),
                mine.get(0));
        if (choice == null) {
            return;
        }

        Reservation r = (Reservation) choice;
        boolean cancelled = reservationService.cancelReservation(
                r.getReservationId(), student.getUsername(), labService);
        if (cancelled) {
            JOptionPane.showMessageDialog(this, "Reservation cancelled.",
                    "Cancel Reservation", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not find that reservation.",
                    "Cancel Reservation", JOptionPane.WARNING_MESSAGE);
        }
        refreshTable();
    }

    private void reportProblem() {
        Computer pc = getSelectedComputer();
        if (pc == null) {
            return;
        }
        javax.swing.JTextArea issueArea = new javax.swing.JTextArea(4, 28);
        issueArea.setLineWrap(true);
        issueArea.setWrapStyleWord(true);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(UiTheme.label("Describe the problem with " + pc.getComputerId() + ":",
                UiTheme.medium(12), UiTheme.SUB_DARK), BorderLayout.NORTH);
        panel.add(new JScrollPane(issueArea), BorderLayout.CENTER);
        int answer = JOptionPane.showConfirmDialog(this, panel, "Report Problem",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        String issue = issueArea.getText();
        if (issue.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please describe the problem.",
                    "Report Problem", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MaintenanceRequest req = maintenanceService.reportIssue(pc, student.getUsername(), issue);
        if (req == null) {
            JOptionPane.showMessageDialog(this, "Could not save the report.",
                    "Report Problem", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Report saved: " + req,
                "Report Problem", JOptionPane.INFORMATION_MESSAGE);
        refreshTable();
    }

    private void logout() {
        dispose();
        new LoginFrame(authService, labService, reservationService, maintenanceService).setVisible(true);
    }
}
