package memorizer.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/memorizerdb";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "Thavanesh9788";

    private static final String DB_URL = getEnvOrDefault("MEMORIZER_DB_URL", DEFAULT_URL);
    private static final String DB_USER = getEnvOrDefault("MEMORIZER_DB_USER", DEFAULT_USER);
    private static final String DB_PASSWORD = getEnvOrDefault("MEMORIZER_DB_PASSWORD", DEFAULT_PASSWORD);

    private static Connection conn = null;

    private DatabaseConnection() {
    }

    public static synchronized Connection getConnection() {
        if (conn == null) {
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("\n[✅] Connected to MySQL database successfully!\n");
                Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::closeQuietly));
            } catch (SQLException e) {
                System.out.println("[❌] Database connection failed: " + e.getMessage());
            }
        }
        return conn;
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private static void closeQuietly() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            } finally {
                conn = null;
            }
        }
    }
}
