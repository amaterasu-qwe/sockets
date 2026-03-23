import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseInit {
    public static void main(String[] args) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");
        Statement st = conn.createStatement();

        st.execute("DROP TABLE IF EXISTS users");
        st.execute("DROP TABLE IF EXISTS messages");
        st.execute("DROP TABLE IF EXISTS sessions");

        st.execute("""
            CREATE TABLE users(
                login TEXT PRIMARY KEY,
                password TEXT
            )
        """);

        st.execute("""
            CREATE TABLE messages(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                login TEXT,
                message TEXT,
                timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """);

        st.execute("""
            CREATE TABLE sessions(
                session_id TEXT PRIMARY KEY,
                login TEXT,
                is_active INTEGER
            )
        """);

        st.execute("INSERT INTO users VALUES('admin','1234')");
        st.execute("INSERT INTO users VALUES('Yura','1111')");

        conn.close();
        System.out.println("DB created");
    }
}