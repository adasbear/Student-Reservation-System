package model;

// Teacher user who can view and reserve computers, like a student
public class Teacher extends User {
    private String department;

    public Teacher(String username, String password, String fullName, String department) {
        super(username, password, fullName, UserRole.TEACHER);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleDescription() {
        return "Teacher - can view, reserve, cancel reservations, and report failed computers.";
    }
}
