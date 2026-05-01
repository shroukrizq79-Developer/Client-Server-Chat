import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    // ✅ تعديل: البورت حسب ID الطالب 20278
    private static final int PORT = 20278;
    private static List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());
    private static ExecutorService pool = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        System.out.println("✅ Server started on port " + PORT);
        try (ServerSocket listener = new ServerSocket(PORT)) {
            while (true) {
                Socket client = listener.accept();
                ClientHandler clientThread = new ClientHandler(client);
                pool.execute(clientThread);
            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                if (c != sender) {
                    c.sendMessage(message);
                }
            }
        }
    }

    static void removeClient(ClientHandler client) {
        synchronized (clients) {
            clients.remove(client);
        }
        broadcast(client.getUserName() + " left the chat", null);
        System.out.println("Active clients: " + clients.size());
    }

    static void addClient(ClientHandler client) {
        synchronized (clients) {
            clients.add(client);
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String name;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Enter your name:");
                name = in.readLine();
                
                // ✅ مهم: نضيف العميل بعد ما عرفنا اسمه
                addClient(this);
                
                System.out.println("✅ " + name + " connected");
                broadcast("🟢 " + name + " joined the chat", this);
                out.println("Welcome " + name + "! Type 'exit' to quit, 'users' to see online users.");

                String input;
                while ((input = in.readLine()) != null) {
                    if (input.equalsIgnoreCase("exit")) {
                        break;
                    } else if (input.equalsIgnoreCase("users")) {
                        showUsers();
                    } else {
                        String formattedMsg = "💬 " + name + ": " + input;
                        System.out.println(formattedMsg);
                        broadcast(formattedMsg, this);
                    }
                }
            } catch (Exception e) {
                System.out.println("⚠️ " + (name != null ? name : "Unknown") + " disconnected: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (Exception e) {}
                removeClient(this);
            }
        }

        void showUsers() {
            StringBuilder list = new StringBuilder("📋 Online users: ");
            synchronized (clients) {
                for (ClientHandler c : clients) {
                    list.append(c.name).append(", ");
                }
            }
            if (list.toString().endsWith(", ")) {
                list.setLength(list.length() - 2);
            }
            out.println(list.toString());
        }

        void sendMessage(String msg) {
            out.println(msg);
        }

        String getUserName() {
            return name;
        }
    }
}