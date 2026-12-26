package service;

import model.Administrator;
import model.Student;
import model.Teacher;
import model.User;
import model.UserRole;
import model.Worker;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

// Handles login and student account registration
public class AuthService implements Serializable {
    private static final long serialVersionUID = 1L;

    private HashMap<String, User> users = new HashMap<>();
    private String lastLoginMessage = "Wrong username, password, or role.";

    public AuthService() {
        // Add some default accounts for testing
        users.put("student1", new Student("student1", "1234", "Abebe Bikila", "Biotechnology"));
        users.put("student2", new Student("student2", "1234", "Sara Tadesse", "Biotechnology"));
        users.put("teacher1", new Teacher("teacher1", "1234", "Tewodros Alemu", "Computer Science"));
        users.put("worker1", new Worker("worker1", "1234", "Marta Girma", "Lab Support"));
        users.put("admin1", new Administrator("admin1", "admin123", "Lab Admin"));
    }

    // Check username, password, and role
    public User login(String username, String password, UserRole role) {
        lastLoginMessage = "Wrong username, password, or role.";
        String key = username.trim().toLowerCase();
        User user = users.get(key);

        if (user == null) {
            return null;
        }
        if (user.getRole() != role) {
            return null;
        }
        if (!user.checkPassword(password)) {
            return null;
        }
        if (!user.isActive()) {
            lastLoginMessage = "This account is disabled. Contact the administrator.";
            return null;
        }
        return user;
    }

    // Explain why the last login failed
    public String getLastLoginMessage() {
        return lastLoginMessage;
    }

    // Create a new student account
    public boolean registerStudent(String username, String password, String fullName, String department) {
        String key = username.trim().toLowerCase();
        if (users.containsKey(key)) {
            return false;
        }
        Student student = new Student(username.trim(), password, fullName.trim(), department.trim());
        users.put(key, student);
        return true;
    }

    // Replace all users with the given list (used when loading from the database)
    public void loadUsers(ArrayList<User> loaded) {
        users.clear();
        if (loaded == null) {
            return;
        }
        for (User user : loaded) {
            if (user != null && user.getUsername() != null) {
                users.put(user.getUsername().trim().toLowerCase(), user);
            }
        }
    }

    public int getUserCount() {
        return users.size();
    }

    // Return all registered users (used by the admin View Registered Users option)
    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // Return only student accounts
    public ArrayList<User> getAllStudents() {
        ArrayList<User> students = new ArrayList<>();
        for (User u : users.values()) {
            if (u.getRole() == UserRole.STUDENT) {
                students.add(u);
            }
        }
        return students;
    }

    // Enable or disable a student account
    public boolean setStudentActive(String username, boolean active) {
        User user = findStudent(username);
        if (user == null) {
            return false;
        }
        user.setActive(active);
        return true;
    }

    // Delete a student account (admin accounts are never deleted)
    public boolean deleteStudent(String username) {
        User user = findStudent(username);
        if (user == null) {
            return false;
        }
        users.remove(user.getUsername().trim().toLowerCase());
        return true;
    }

    // Set a new password for a student account
    public boolean resetPassword(String username, String newPassword) {
        User user = findStudent(username);
        if (user == null || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        user.setPassword(newPassword);
        return true;
    }

    private User findStudent(String username) {
        if (username == null) {
            return null;
        }
        User user = users.get(username.trim().toLowerCase());
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return null;
        }
        return user;
    }
}
