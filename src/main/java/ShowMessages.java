import java.sql.*;

public class ShowMessages {
    public static void main(String[] args) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM messages");

        System.out.println("История сообщений:\n");

        while (rs.next()) {
            System.out.println(
                    rs.getInt("id") + " | " +
                            rs.getString("login") + " | " +
                            rs.getString("message") + " | " +
                            rs.getString("timestamp")
            );
        }

        conn.close();
    }
}