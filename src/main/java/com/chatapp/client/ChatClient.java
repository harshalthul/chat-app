package com.chatapp.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 12345;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private ChatController controller;
    private boolean running = false;

    public ChatClient(ChatController controller) {
        this.controller = controller;
    }

    public void connect() throws IOException {
        socket = new Socket(SERVER_IP, PORT);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        running = true;

        new Thread(this::listenForMessages).start();
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void listenForMessages() {
        try {
            String message;
            while (running && (message = in.readLine()) != null) {
                final String msgToHandle = message;
                javafx.application.Platform.runLater(() -> controller.handleIncomingMessage(msgToHandle));
            }
        } catch (IOException e) {
            if (running) {
                System.out.println("Disconnected from server.");
            }
        }
    }

    public void disconnect() {
        running = false;
        try {
            if (socket != null) socket.close();
            if (in != null) in.close();
            if (out != null) out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
