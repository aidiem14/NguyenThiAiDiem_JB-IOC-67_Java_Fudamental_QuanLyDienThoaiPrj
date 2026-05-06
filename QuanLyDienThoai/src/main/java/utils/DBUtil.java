package utils;

import java.sql.*;

public class DBUtil {
    private static final String url = "jdbc:postgresql://localhost:5432/QuanLyDienThoai";
    private static final String user = "postgres";
    private static final String password = "12345678";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            //Nạp lớp thư viện
            Class.forName("org.postgresql.Driver");

            //Mở kết nối
            conn = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return conn;
    }

    public static void closeAll (Connection conn, PreparedStatement ps, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
