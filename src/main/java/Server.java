import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {

    static List<Socket> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(12346);
        System.out.println("Server started...");

        while (true) {
            Socket client = server.accept();
            new Thread(() -> {
                try {
                    handleClient(client);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).start();
        }
    }

    static void handleClient(Socket socket) throws Exception {
        String login = null;

        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            System.out.println("Connected: " + socket);

            login = in.readLine();

            if (isUserLoggedIn(login)) {
                out.println("ALREADY_LOGGED");
                return;
            }

            String result = checkUser(login, null, false);

            if (result.equals("NO_USER")) {
                out.println("NEW_USER");
                String password = in.readLine();
                checkUser(login, password, true);
                out.println("AUTH_OK");
            } else {
                out.println("ASK_PASS");
                String password = in.readLine();

                if (checkUser(login, password, false).equals("WRONG_PASS")) {
                    out.println("WRONG_PASS");
                    return;
                }

                out.println("AUTH_OK");
            }

            createSession(login);
            clients.add(socket);

            broadcast("🟢 " + login + " вошёл");

            String msg;
            while ((msg = in.readLine()) != null) {
                saveMessage(login, msg);
                broadcast("[" + login + "] " + msg);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { socket.close(); } catch (Exception ignored) {}

            if (login != null) {
                closeSession(login);
                broadcast("🔴 " + login + " вышел");
            }

            clients.remove(socket);
        }
    }

    // ===== DB METHODS =====

    static String checkUser(String login, String password, boolean createNew) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

        PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE login=?");
        ps.setString(1, login);

        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            if (createNew && password != null) {
                PreparedStatement ins = conn.prepareStatement("INSERT INTO users VALUES (?,?)");
                ins.setString(1, login);
                ins.setString(2, password);
                ins.executeUpdate();
                conn.close();
                return "CREATED";
            }
            conn.close();
            return "NO_USER";
        }

        if (!rs.getString("password").equals(password)) {
            conn.close();
            return "WRONG_PASS";
        }

        conn.close();
        return "OK";
    }

    static void saveMessage(String login, String message) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO messages(login, message) VALUES (?, ?)"
        );
        ps.setString(1, login);
        ps.setString(2, message);
        ps.executeUpdate();

        conn.close();
    }

    static boolean isUserLoggedIn(String login) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

        PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM sessions WHERE login=? AND is_active=1"
        );
        ps.setString(1, login);

        ResultSet rs = ps.executeQuery();
        boolean result = rs.next();

        conn.close();
        return result;
    }

    static void createSession(String login) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO sessions VALUES (?, ?, 1)"
        );
        ps.setString(1, UUID.randomUUID().toString());
        ps.setString(2, login);

        ps.executeUpdate();
        conn.close();
    }

    static void closeSession(String login) throws Exception {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");

        PreparedStatement ps = conn.prepareStatement(
                "UPDATE sessions SET is_active=0 WHERE login=?"
        );
        ps.setString(1, login);

        ps.executeUpdate();
        conn.close();
    }

    static void broadcast(String message) {
        for (Socket client : clients) {
            try {
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                out.println(message);
            } catch (Exception e) {
                try { client.close(); } catch (Exception ignored) {}
                clients.remove(client);
            }
        }
    }
}