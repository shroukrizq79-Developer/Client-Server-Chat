package whats_app;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;

public class ClientGUI extends Application {
    private static final String SERVER_IP = "localhost";
    private static final int PORT = 20278;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String userName;

    private TextArea chatArea;
    private TextField inputField;
    private ListView<String> usersList;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        // طلب اسم المستخدم أولاً
        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Chat Client");
        nameDialog.setHeaderText("Enter your name:");
        nameDialog.setContentText("Name:");
        userName = nameDialog.showAndWait().orElse("Guest");

        primaryStage.setTitle("Chat App - " + userName);

        // إنشاء الواجهة
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setPrefHeight(400);

        inputField = new TextField();
        inputField.setOnAction(e -> sendMessage());

        Button sendButton = new Button("Send");
        sendButton.setOnAction(e -> sendMessage());

        HBox inputBox = new HBox(10, inputField, sendButton);
        HBox.setHgrow(inputField, Priority.ALWAYS);  // ✅ تصحيح هنا
        inputBox.setPadding(new Insets(10));

        usersList = new ListView<>();
        usersList.setPrefWidth(150);

        statusLabel = new Label("Connecting to server...");
        statusLabel.setStyle("-fx-text-fill: orange;");

        VBox chatBox = new VBox(10, chatArea, inputBox);
        VBox.setVgrow(chatArea, Priority.ALWAYS);  // ✅ تصحيح هنا

        HBox mainContent = new HBox(10, chatBox, usersList);
        HBox.setHgrow(chatBox, Priority.ALWAYS);  // ✅ تصحيح هنا
        mainContent.setPadding(new Insets(10));

        VBox mainLayout = new VBox(10, statusLabel, mainContent);
        mainLayout.setPadding(new Insets(10));

        Scene scene = new Scene(mainLayout, 800, 500);
        primaryStage.setScene(scene);
        primaryStage.show();

        // الاتصال بالسيرفر
        connectToServer();
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                socket = new Socket(SERVER_IP, PORT);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                Platform.runLater(() -> {
                    statusLabel.setText("✓ Connected to server");
                    statusLabel.setStyle("-fx-text-fill: green;");
                });
                
                // إرسال الاسم
                out.println(userName);
                
                // قراءة رسالة الترحيب
                String welcome = in.readLine();
                Platform.runLater(() -> chatArea.appendText(welcome + "\n"));
                
                String line;
                while ((line = in.readLine()) != null) {
                    final String msg = line;
                    Platform.runLater(() -> {
                        if (msg.startsWith("📋 Online users:")) {
                            updateUsersList(msg);
                        } else {
                            chatArea.appendText(msg + "\n");
                        }
                    });
                }
            } catch (IOException e) {
                Platform.runLater(() -> {
                    statusLabel.setText("✗ Disconnected: " + e.getMessage());
                    statusLabel.setStyle("-fx-text-fill: red;");
                });
            }
        }).start();
    }

    private void updateUsersList(String usersMessage) {
        // استخراج الأسماء من الـ message
        String users = usersMessage.replace("📋 Online users: ", "");
        if (users.isEmpty() || users.equals("📋 Online users: ")) {
            usersList.getItems().clear();
            return;
        }
        String[] names = users.split(", ");
        usersList.getItems().clear();
        for (String name : names) {
            if (!name.trim().isEmpty()) {
                usersList.getItems().add(name.trim());
            }
        }
    }

    private void sendMessage() {
        String msg = inputField.getText().trim();
        if (!msg.isEmpty()) {
            out.println(msg);
            inputField.clear();
            if (msg.equalsIgnoreCase("exit")) {
                Platform.runLater(() -> Platform.exit());
            }
        }
    }

    @Override
    public void stop() {
        try {
            if (out != null) out.println("exit");
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}