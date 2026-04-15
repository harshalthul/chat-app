package com.chatapp.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("LOGIN:")) {
                    handleLogin(message);
                } else if (message.startsWith("REGISTER:")) {
                    handleRegister(message);
                } else if (message.startsWith("MSG:")) {
                    handleChatMessage(message);
                } else if (message.startsWith("TYPING:")) {
                    ChatServer.broadcastMessage(message, this);
                } else if (message.startsWith("STOP_TYPING:")) {
                    ChatServer.broadcastMessage(message, this);
                }
            }
        } catch (IOException e) {
            System.out.println("Error handling client: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void handleLogin(String msg) {
        String[] parts = msg.substring(6).split(":", 2);
        if (parts.length == 2) {
            String user = parts[0];
            String pass = parts[1];
            if (DatabaseManager.authenticateUser(user, pass)) {
                this.username = user;
                out.println("LOGIN_SUCCESS");
                ChatServer.activeHandlers.add(this);
                ChatServer.broadcastMessage("SYS:" + username + " has joined the chat.", this);
                ChatServer.updateOnlineUsersList();
                System.out.println(username + " logged in.");
            } else {
                out.println("LOGIN_FAILED");
            }
        }
    }

    private void handleRegister(String msg) {
        String[] parts = msg.substring(9).split(":", 2);
        if (parts.length == 2) {
            String user = parts[0];
            String pass = parts[1];
            if (DatabaseManager.registerUser(user, pass)) {
                out.println("REGISTER_SUCCESS");
            } else {
                out.println("REGISTER_FAILED");
            }
        }
    }

    private void handleChatMessage(String msg) {
        String chatContent = msg.substring(4);
        DatabaseManager.saveMessage(username, chatContent);
        // Format broadcast as SENDER:Content
        ChatServer.broadcastMessage("CHAT:" + username + ":" + chatContent, this);
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public String getUsername() {
        return username;
    }

    private void cleanup() {
        try {
            if (username != null) {
                ChatServer.activeHandlers.remove(this);
                ChatServer.broadcastMessage("SYS:" + username + " has left the chat.", this);
                ChatServer.updateOnlineUsersList();
                System.out.println(username + " disconnected.");
            }
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
