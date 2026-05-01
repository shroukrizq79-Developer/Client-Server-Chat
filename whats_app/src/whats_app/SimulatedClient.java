package whats_app;

import java.io.*;
import java.net.Socket;

public class SimulatedClient {
    private String name;
    
    public SimulatedClient(String name) {
        this.name = name;
    }
    
    public void start() {
        new Thread(() -> {
            try {
                Socket socket = new Socket("localhost", 20278);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                
                // إرسال الاسم
                out.println(name);
                System.out.println("🤖 " + name + " connected");
                
                // قراءة رسالة الترحيب
                in.readLine(); // Enter your name
                String welcome = in.readLine(); // Welcome message
                
                // إرسال 3 رسائل تلقائية
                String[] messages = {"Hello everyone!", "I'm a bot 🤖", "Testing chat..."};
                for (String msg : messages) {
                    Thread.sleep(3000);
                    out.println(msg);
                    System.out.println("🤖 " + name + ": " + msg);
                }
                
                // الخروج
                Thread.sleep(2000);
                out.println("exit");
                socket.close();
                System.out.println("🤖 " + name + " disconnected");
                
            } catch (Exception e) {
                System.out.println("❌ " + name + " error: " + e.getMessage());
            }
        }).start();
    }
    
    public static void main(String[] args) {
        // شغل 3 عملاء وهميين
        for (int i = 1; i <= 3; i++) {
            SimulatedClient bot = new SimulatedClient("Bot_" + i);
            bot.start();
            try { Thread.sleep(1000); } catch (Exception e) {}
        }
        System.out.println("✅ 3 simulated clients started!");
    }
}