package chat.server;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {

    private static final int MAX_MSG_LENGTH = 200;

    private ChatServer server;
    private final Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(ChatServer server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("[SERVER] Введите имя пользователя: ");
            username = in.readLine();

            server.broadcast("[SERVER] " + username + " подключился к чату");

            String msg;

            while ((msg = in.readLine()) != null) {
                if (msg.length() > MAX_MSG_LENGTH) {
                    out.println("[SERVER] Ошибка: длина сообщения превышает 200 символов");
                    continue;
                }
                server.broadcast("[" + username + "] " + msg);
            }

        } catch (IOException e) {
            System.out.println("[SERVER] Ошибка при чтении от клиента " + username);
        } finally {
            server.broadcast("[SERVER] " + username + " вышел из чата");
            server.removeClient(this);
            close();
        }
    }

    public void sendMsg(String s) {
        try {
            out.println(s);
        } catch (Exception ignored) {}
    }

    public void close() {
        try {
            if (in != null)  in.close();
            if (out != null) out.close();
            socket.close();
        } catch (IOException ignored) {}
    }
}
