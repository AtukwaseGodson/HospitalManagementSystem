package clentServer;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class HospitalServer {
    private ServerSocket serverSocket;
    private final ExecutorService executorService;
    private static final int PORT = 5000;
    private volatile boolean running = true;

    public HospitalServer() {
        executorService = Executors.newFixedThreadPool(10); // Thread pool for handling multiple clients
        startServer();
    }

    // Start the server to listen for client connections
    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                System.out.println("Server started on port " + PORT);

                while (running) {
                    try {
                        // Accept client connections
                        Socket clientSocket = serverSocket.accept();
                        // Create a handler for each client connection
                        ClientHandler handler = new ClientHandler(clientSocket, this);
                        // Execute the handler in a separate thread
                        executorService.execute(handler);
                    } catch (IOException e) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                System.err.println("Server error: " + e.getMessage());
            }
        }).start();
    }

    // Log messages to the console
    public void logMessage(String message) {
        System.out.println(message);
    }

    public static void main(String[] args) {
        new HospitalServer();
    }
}
