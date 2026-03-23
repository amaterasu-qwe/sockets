import java.io.*;
import java.net.Socket;

public class Client {

    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("127.0.0.1", 12346);

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

        System.out.print("Login: ");
        String login = console.readLine();

        out.println(login);

        String response = in.readLine();

        if (response.equals("ALREADY_LOGGED")) {
            System.out.println("❌ Уже в сети");
            socket.close();
            return;
        }

        if (response.equals("NEW_USER")) {
            System.out.print("Создайте пароль: ");
            out.println(console.readLine());
        } else if (response.equals("ASK_PASS")) {
            System.out.print("Введите пароль: ");
            out.println(console.readLine());
        }

        if (!in.readLine().equals("AUTH_OK")) {
            System.out.println("Ошибка авторизации");
            socket.close();
            return;
        }

        System.out.println("✅ Вы в чате");

        // поток чтения
        new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println(msg);
                }
            } catch (Exception ignored) {}
        }).start();

        // поток записи
        String msg;
        while ((msg = console.readLine()) != null) {
            if (msg.equalsIgnoreCase("exit")) {
                socket.close();
                break;
            }
            out.println(msg);
        }
    }
}