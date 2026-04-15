package com.chatapp.client;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;

public class ChatController {

    @FXML private VBox loginPane;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label loginErrorLabel;

    @FXML private HBox chatPane;
    @FXML private VBox messageContainer;
    @FXML private ScrollPane scrollPane;
    @FXML private TextField messageField;
    @FXML private ListView<String> onlineUsersList;
    @FXML private Label typingIndicator;
    @FXML private Label currentUserLabel;

    private ChatClient client;
    private String currentUsername;
    private PauseTransition typingTimer;
    private boolean isTyping = false;

    @FXML
    public void initialize() {
        chatPane.setVisible(false);
        chatPane.setManaged(false);
        loginPane.setVisible(true);
        loginPane.setManaged(true);

        client = new ChatClient(this);
        try {
            client.connect();
        } catch (IOException e) {
            loginErrorLabel.setText("Could not connect to server.");
        }

        // Auto-scroll to bottom when new messages arrive
        messageContainer.heightProperty().addListener((obs, oldVal, newVal) -> scrollPane.setVvalue(1.0));

        // Typing indicator logic
        typingTimer = new PauseTransition(Duration.seconds(2));
        typingTimer.setOnFinished(e -> stopTyping());

        messageField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.isEmpty() && !isTyping) {
                isTyping = true;
                client.sendMessage("TYPING:" + currentUsername);
            }
            typingTimer.playFromStart();
        });
    }

    @FXML
    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText().trim();
        if (!user.isEmpty() && !pass.isEmpty()) {
            currentUsername = user;
            client.sendMessage("LOGIN:" + user + ":" + pass);
        }
    }

    @FXML
    private void handleRegister() {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText().trim();
        if (!user.isEmpty() && !pass.isEmpty()) {
            client.sendMessage("REGISTER:" + user + ":" + pass);
        }
    }

    @FXML
    private void handleSend() {
        String text = messageField.getText().trim();
        if (!text.isEmpty()) {
            client.sendMessage("MSG:" + text);
            addMessageBubble(text, true, currentUsername);
            messageField.clear();
            stopTyping();
        }
    }

    private void stopTyping() {
        if (isTyping) {
            isTyping = false;
            client.sendMessage("STOP_TYPING:" + currentUsername);
        }
    }

    public void handleIncomingMessage(String message) {
        if (message.equals("LOGIN_SUCCESS")) {
            showChatPane();
        } else if (message.equals("LOGIN_FAILED")) {
            loginErrorLabel.setText("Invalid username or password.");
        } else if (message.equals("REGISTER_SUCCESS")) {
            loginErrorLabel.setText("Registration successful! Please login.");
            loginErrorLabel.setStyle("-fx-text-fill: #4ade80;");
        } else if (message.equals("REGISTER_FAILED")) {
            loginErrorLabel.setText("Username may already exist.");
        } else if (message.startsWith("CHAT:")) {
            String[] parts = message.substring(5).split(":", 2);
            if (parts.length == 2 && !parts[0].equals(currentUsername)) {
                addMessageBubble(parts[1], false, parts[0]);
            }
        } else if (message.startsWith("SYS:")) {
            addSystemMessage(message.substring(4));
        } else if (message.startsWith("ONLINE_USERS:")) {
            updateOnlineUsers(message.substring(13));
        } else if (message.startsWith("TYPING:")) {
            showTyping(message.substring(7));
        } else if (message.startsWith("STOP_TYPING:")) {
            hideTyping();
        }
    }

    private void showChatPane() {
        loginPane.setVisible(false);
        loginPane.setManaged(false);
        chatPane.setVisible(true);
        chatPane.setManaged(true);
        currentUserLabel.setText("Logged in as: " + currentUsername);
    }

    private void addMessageBubble(String text, boolean isSelf, String sender) {
        HBox row = new HBox();
        row.setPrefWidth(messageContainer.getWidth() - 20); // Dynamic width logic would be better but this suffices

        VBox bubble = new VBox();
        bubble.getStyleClass().add("message-bubble");
        bubble.getStyleClass().add(isSelf ? "bubble-self" : "bubble-other");

        Label senderLabel = new Label(isSelf ? "You" : sender);
        senderLabel.getStyleClass().add("message-sender");

        Label contentLabel = new Label(text);
        contentLabel.getStyleClass().add("message-content");
        contentLabel.setWrapText(true);

        bubble.getChildren().addAll(senderLabel, contentLabel);

        if (isSelf) {
            row.setAlignment(Pos.CENTER_RIGHT);
        } else {
            row.setAlignment(Pos.CENTER_LEFT);
        }
        
        row.getChildren().add(bubble);
        messageContainer.getChildren().add(row);
    }

    private void addSystemMessage(String text) {
        Label sysLabel = new Label(text);
        sysLabel.getStyleClass().add("system-message");
        HBox row = new HBox(sysLabel);
        row.setAlignment(Pos.CENTER);
        messageContainer.getChildren().add(row);
    }

    private void updateOnlineUsers(String usersString) {
        onlineUsersList.getItems().clear();
        if (!usersString.isEmpty()) {
            String[] users = usersString.split(",");
            for (String u : users) {
                if (!u.isEmpty() && !u.equals(currentUsername)) {
                    onlineUsersList.getItems().add(u);
                }
            }
        }
    }

    private void showTyping(String user) {
        if (!user.equals(currentUsername)) {
            typingIndicator.setText(user + " is typing...");
            typingIndicator.setVisible(true);
        }
    }

    private void hideTyping() {
        typingIndicator.setVisible(false);
    }

    public void disconnect() {
        if (client != null) {
            client.disconnect();
        }
    }
}
