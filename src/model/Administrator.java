package model;

// Admin user who manages computers, reservations, and maintenance
public class Administrator extends User {
    public Administrator(String username, String password, String fullName) {
        super(username, password, fullName, UserRole.ADMIN);
    }

    @Override
    public String getRoleDescription() {
        return "Administrator - manages all 120 lab computers and reports.";
    }
}
