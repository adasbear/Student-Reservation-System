package model;

// Student user who can view and reserve computers
public class Student extends User {
    private String department;

    public Student(String username, String password, String fullName, String department) {
        super(username, password, fullName, UserRole.STUDENT);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleDescription() {
        return "Student - can view, reserve, cancel reservations, and report failed computers.";
    }
}
