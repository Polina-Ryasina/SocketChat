package chat.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.io.PrintWriter;


public class ChatServer {
    private static final int MAX_CLIENTS = 10;
    private static boolean running = false;

    private ServerSocket serverSocket;
    private static final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());

    public void start(int port) throws IOException {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[SERVER] Сервер запущен на порту " + port);

            while (running) {
                try {
                    Socket client = serverSocket.accept();

                    if (!running) {
                        stop();
                        break;
                    }

                    if (clients.size() >= MAX_CLIENTS) {
                        PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                        out.println("[SERVER] Сервер переполнен. Попробуйте позже.");
                        client.close();
                        continue;
                    }

                    ClientHandler handler = new ClientHandler(this, client);
                    clients.add(handler);
                    handler.start();

                } catch (IOException e) {
                    if (running) {
                        System.out.println("[SERVER] Ошибка при подключении клиента");
                    } else {
                        stop();
                    }
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("[SERVER] Не удалось запустить сервер");
        } finally {
            closeAll();
        }
    }


    public static void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                c.sendMsg(message);
            }
        }
    }

    public static void removeClient(ClientHandler c) {
        clients.remove(c);
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}

        closeAll();
    }

    static void closeAll() {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                c.close();
            }
        }
    }

    public static void main(String[] args) {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        ChatServer server = new ChatServer();
        int port = 0;

        while (true) {
            try {
                System.out.print("[SERVER] Введите порт сервера: ");
                port = Integer.parseInt(console.readLine());

                ServerSocket test = new ServerSocket(port);
                test.close();
                break;

            } catch (IOException e) {
                System.out.println("[SERVER] Порт занят или недоступен. Попробуйте другой.");
            } catch (NumberFormatException e) {
                System.out.println("[SERVER] Некорректный номер порта. Введите число.");
            }
        }

        final int serverPort = port;
        Thread serverThread = new Thread(() -> {
            try {
                running = true;
                server.start(serverPort);
            } catch (IOException e) {
                System.out.println("[SERVER] Ошибка сервера: " + e.getMessage());
            }
        });
        serverThread.start();

        try {
            String cmd;
            while ((cmd = console.readLine()) != null) {
                if ("stop".equalsIgnoreCase(cmd)) {
                    running = false;
                    server.stop();
                    System.out.println("[SERVER] Сервер остановлен.");
                    break;
                }
            }
        } catch (IOException ignored) {
        }
    }
}
