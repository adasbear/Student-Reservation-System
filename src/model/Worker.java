package model;

// Worker user who can view and reserve computers, like a student
public class Worker extends User {
    private String department;

    public Worker(String username, String password, String fullName, String department) {
        super(username, password, fullName, UserRole.WORKER);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleDescription() {
        return "Worker - can view, reserve, cancel reservations, and report failed computers.";
    }
}
