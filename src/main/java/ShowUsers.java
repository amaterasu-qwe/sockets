import java.sql.*;

public class ShowUsers {

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db")) {

            String sql = "SELECT login, password FROM users";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            System.out.println("Список пользователей:\n");

            while (rs.next()) {
                String login = rs.getString("login");
                String password = rs.getString("password");

                System.out.println("Login: " + login + " | Password: " + password);
            }

        } catch (Exception e) {
            System.out.println("Ошибка:");
            e.printStackTrace();
        }
    }
}