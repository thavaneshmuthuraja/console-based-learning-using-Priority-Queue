package memorizer;

import memorizer.service.DatabaseConnection;
import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn != null) {
            System.out.println("✅ Connection test successful!");
        } else {
            System.out.println("❌ Connection test failed!");
        }
    }
}
