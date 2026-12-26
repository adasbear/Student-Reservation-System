package ui;

import model.User;
import model.UserRole;
import service.AuthService;
import service.LabService;
import service.MaintenanceService;
import service.ReservationService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

// First window of the GUI: login with a role selector, plus a register option.
// On success it opens the Student or Admin dashboard with the same service objects.
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final LabService labService;
    private final ReservationService reservationService;
    private final MaintenanceService maintenanceService;

    private final JTextField usernameField = UiTheme.textField(20);
    private final JPasswordField passwordField = UiTheme.passwordField(20);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Student", "Teacher", "Worker", "Administrator"});
    private final JButton loginButton = UiTheme.primaryButton("Login");
    private final JButton registerButton = UiTheme.secondaryButton("Register New Student");

    public LoginFrame(AuthService authService,
                      LabService labService,
                      ReservationService reservationService,
                      MaintenanceService maintenanceService) {
        this.authService = authService;
        this.labService = labService;
        this.reservationService = reservationService;
        this.maintenanceService = maintenanceService;

        setTitle("Computer Lab Seat Reservation System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.WHITE);
        setContentPane(root);

        // Header bar with the small orange label and the big white heading
        JLabel sub = UiTheme.label("Shaggar Institute of Technology", UiTheme.regular(13), UiTheme.MINT);
        root.add(UiTheme.header("Computer Lab", "Computer Lab Seat Reservation System", sub, null),
                BorderLayout.NORTH);

        // White card in the center of the page
        root.add(buildCenter(), BorderLayout.CENTER);

        // Dark teal footer strip
        root.add(UiTheme.footer("Shaggar Institute of Technology  ·  Computer Lab Seat Reservation System"),
                BorderLayout.SOUTH);

        UiTheme.styleCombo(roleBox);
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> showRegisterDialog());

        pack();
        setLocationRelativeTo(null);
    }

    // Center panel: one white card with the login form
    private JComponent buildCenter() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(UiTheme.WHITE);
        center.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel card = UiTheme.card(28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(left(UiTheme.kicker("Computer Lab")));
        card.add(Box.createVerticalStrut(8));
        card.add(left(UiTheme.label("Sign in to your account", UiTheme.bold(22), UiTheme.PRIMARY)));
        card.add(Box.createVerticalStrut(6));
        card.add(left(UiTheme.label("Use your student, teacher, worker, or administrator account to continue.",
                UiTheme.regular(13), UiTheme.SUB)));
        card.add(Box.createVerticalStrut(20));

        card.add(fieldRow("Username", usernameField));
        card.add(Box.createVerticalStrut(14));
        card.add(fieldRow("Password", passwordField));
        card.add(Box.createVerticalStrut(14));
        card.add(fieldRow("Role", roleBox));
        card.add(Box.createVerticalStrut(22));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(loginButton);
        buttons.add(registerButton);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(380, 46));
        buttons.setPreferredSize(new Dimension(380, 46));
        card.add(buttons);

        card.add(Box.createVerticalStrut(14));
        card.add(left(UiTheme.label("Demo accounts:  student1 / 1234   ·   teacher1 / 1234   ·   worker1 / 1234   ·   admin1 / admin123",
                UiTheme.regular(12), UiTheme.SUB)));

        center.add(card);
        return center;
    }

    // Small label above an input field
    private JPanel fieldRow(String labelText, JComponent field) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(380, 70));

        JLabel label = UiTheme.label(labelText, UiTheme.medium(12), UiTheme.SUB_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(380, 42));
        field.setPreferredSize(new Dimension(380, 42));

        row.add(label);
        row.add(Box.createVerticalStrut(6));
        row.add(field);
        return row;
    }

    private JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    // Check the login details with AuthService, then open the right dashboard
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        UserRole role;
        if (roleBox.getSelectedIndex() == 1) {
            role = UserRole.TEACHER;
        } else if (roleBox.getSelectedIndex() == 2) {
            role = UserRole.WORKER;
        } else if (roleBox.getSelectedIndex() == 3) {
            role = UserRole.ADMIN;
        } else {
            role = UserRole.STUDENT;
        }

        User user = authService.login(username, password, role);
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    authService.getLastLoginMessage(),
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (user.getRole() == UserRole.ADMIN) {
            new AdminDashboardFrame(user, authService, labService, reservationService, maintenanceService)
                    .setVisible(true);
        } else {
            new StudentDashboardFrame(user, authService, labService, reservationService, maintenanceService)
                    .setVisible(true);
        }
        dispose();
    }

    // Small dialog to register a new student account
    private void showRegisterDialog() {
        JTextField fullNameField = UiTheme.textField(18);
        JTextField usernameField2 = UiTheme.textField(18);
        JPasswordField passwordField2 = UiTheme.passwordField(18);
        JTextField departmentField = UiTheme.textField(18);

        JPanel panel = new JPanel();
        panel.setBackground(UiTheme.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(left(UiTheme.kicker("New Account")));
        panel.add(Box.createVerticalStrut(6));
        panel.add(left(UiTheme.label("Register New Student", UiTheme.bold(18), UiTheme.PRIMARY)));
        panel.add(Box.createVerticalStrut(14));
        panel.add(fieldRow("Full Name", fullNameField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Username", usernameField2));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Password", passwordField2));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldRow("Department", departmentField));

        int result = JOptionPane.showConfirmDialog(this, panel, "Register New Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String fullName = fullNameField.getText().trim();
        String username = usernameField2.getText().trim();
        String password = new String(passwordField2.getPassword());
        String department = departmentField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || department.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Register", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = authService.registerStudent(username, password, fullName, department);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Account created! You can now log in.",
                    "Register", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists.",
                    "Register", JOptionPane.WARNING_MESSAGE);
        }
    }
}
