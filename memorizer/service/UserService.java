package memorizer.service;

import memorizer.model.User;
import java.sql.*;

public class UserService {
    private Connection conn;

    public UserService() {
        this.conn = DatabaseConnection.getConnection();
        createUserTable();
    }

    private void createUserTable() {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE,
                    password VARCHAR(50)
                )
            """);
        } catch (SQLException e) {
            System.out.println("Error creating users table: " + e.getMessage());
        }
    }

    public boolean register(String username, String password) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users(username, password) VALUES (?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            System.out.println("\nRegistration successful!\n");
            return true;
        } catch (SQLException e) {
            System.out.println("\n Username already exists or DB error.\n");
            return false;
        }
    }

    public User login(String username, String password) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("\n Login successful! Welcome, " + username + "!\n");
                return new User(rs.getInt("id"), username);
            } else {
                System.out.println("\nInvalid username or password.\n");
                return null;
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
            return null;
        }
    }
}
