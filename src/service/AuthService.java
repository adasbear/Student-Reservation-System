package service;

import model.Administrator;
import model.Student;
import model.User;
import model.UserRole;

import java.util.ArrayList;
import java.util.HashMap;

// Handles login and student account registration
public class AuthService {
    private HashMap<String, User> users = new HashMap<>();

    public AuthService() {
        // Add some default accounts for testing
        users.put("student1", new Student("student1", "1234", "Abebe Bikila", "Biotechnology"));
        users.put("student2", new Student("student2", "1234", "Sara Tadesse", "Biotechnology"));
        users.put("admin1", new Administrator("admin1", "admin123", "Lab Admin"));
    }

    // Check username, password, and role
    public User login(String username, String password, UserRole role) {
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
        return user;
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

    public int getUserCount() {
        return users.size();
    }

    // Return all registered users (used by the admin View Registered Users option)
    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
}
