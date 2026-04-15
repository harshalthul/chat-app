package com.chatapp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class ChatServer {
    private static final int PORT = 12345;
    // Thread-safe list of active handlers
    static List<ClientHandler> activeHandlers = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) {
        System.out.println("Starting Chat Server...");
        DatabaseManager.initialize();
        System.out.println("Database initialized.");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Chat Server is listening on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void broadcastMessage(String message, ClientHandler sender) {
        synchronized (activeHandlers) {
            for (ClientHandler handler : activeHandlers) {
                // If you want everyone to see it including the sender, omit the if check.
                // Normally the sender renders their own message locally, but broadcasting is easier to manage state.
                if (handler != sender && handler.getUsername() != null) {
                    handler.sendMessage(message);
                }
            }
        }
    }
    
    // Broadcast message to everyone, including special control messages
    public static void broadcastAll(String message) {
        synchronized (activeHandlers) {
            for (ClientHandler handler : activeHandlers) {
                if (handler.getUsername() != null) {
                    handler.sendMessage(message);
                }
            }
        }
    }

    public static void updateOnlineUsersList() {
        StringBuilder users = new StringBuilder("ONLINE_USERS:");
        synchronized (activeHandlers) {
            for (ClientHandler handler : activeHandlers) {
                if (handler.getUsername() != null) {
                    users.append(handler.getUsername()).append(",");
                }
            }
        }
        broadcastAll(users.toString());
    }
}
