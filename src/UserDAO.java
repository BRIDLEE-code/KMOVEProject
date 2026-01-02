import java.sql.*;

public class UserDAO {

    private static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/kmove_db"; 
        String user = "root"; 
        String password = "audgnl"; 
        return DriverManager.getConnection(url, user, password);
    }

    // 로그인 체크
    public static String checkLogin(String username, String password) {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("role"); // admin 또는 user
            }
            rs.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null; // 로그인 실패
    }
}