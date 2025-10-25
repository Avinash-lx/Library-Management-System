package library.management.system.dao;

import library.management.system.database.DatabaseConnection;
import library.management.system.model.User;
import java.sql.*;

public class UserDAO {

    public User authenticate(String username, String password) {
        System.out.println("=== DATABASE AUTHENTICATION ===");
        System.out.println("Searching for: username='" + username + "', password='" + password + "'");

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            System.out.println("Executing SQL query...");
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ USER FOUND IN DATABASE!");
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));
                System.out.println("User details: " + user.getUsername() + " | " + user.getRole());
                return user;
            } else {
                System.out.println("❌ NO USER FOUND with these credentials");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("❌ DATABASE ERROR: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
