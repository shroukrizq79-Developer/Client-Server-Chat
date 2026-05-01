import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    // ✅ البورت نفس اللي في السيرفر
    private static final String SERVER_IP = "localhost";
    private static final int PORT = 20278;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_IP, PORT)) {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            // Thread for reading messages from server
            Thread readerThread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("❌ Connection to server lost.");
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();

            // Send messages to server
            while (true) {
                String msg = scanner.nextLine();
                out.println(msg);
                if (msg.equalsIgnoreCase("exit")) {
                    System.out.println("👋 Disconnecting...");
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Cannot connect to server: " + e.getMessage());
        }
    }
}