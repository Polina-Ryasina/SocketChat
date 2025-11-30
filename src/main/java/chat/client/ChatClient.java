package chat.client;

import java.io.*;
import java.net.Socket;

public class ChatClient {

    public static void main(String[] args) {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        Socket socket = null;

        while (true) {
            try {
                System.out.print("[SERVER] Введите адрес сервера: ");
                String host = console.readLine();
                System.out.print("[SERVER] Введите порт: ");
                int port = Integer.parseInt(console.readLine());
                socket = new Socket(host, port);
                break;
            } catch (Exception e) {
                System.out.println("Ошибка подключения. Попробуйте еще раз.");
            }
        }

        System.out.println("Подключено!");

        try {
            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            Thread listener = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                    System.out.println("[SERVER] Соединение закрыто сервером.");
                    System.exit(0);
                } catch (IOException e) {
                    System.out.println("[SERVER] Соединение потеряно");
                    System.exit(0);
                }
            });

            listener.start();

            String msg;
            while ((msg = console.readLine()) != null) {
                out.println(msg);
            }

        } catch (Exception e) {
            System.out.println("Ошибка работы клиента.");
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}
