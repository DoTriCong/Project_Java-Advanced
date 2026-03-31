package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/cyber_center_db";
    private static final String USER = "root";
    private static final String PASSWORD = "123456Â";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver không tìm thấy");
            e.printStackTrace();
        }
    }

    // Lấy kết nối đến database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

   // Phương thức test kết nối database
    public static void testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println(" Kết nối Database thành công!");
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi kết nối Database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
