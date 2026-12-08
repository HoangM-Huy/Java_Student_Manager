package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


public class Server {
    private ServerSocket serverSocket;
    private volatile boolean running;
    private StudentManager studentManager;

    public Server(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        studentManager = new StudentManager();
    }

    public void start() {
        running = true;
        System.out.println("Server started on port " + serverSocket.getLocalPort());

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());
                ClientHandler clientHandler = new ClientHandler(clientSocket, studentManager);
                Thread thread = new Thread(clientHandler);
                thread.start();

            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting client connection: " + e.getMessage());
                }
            }
        }
    }

    public void stop() {
        running = false;

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("Server stopped.");
    }

    public static void main(String[] args) {
        try {
        Server server = new Server(5000);
        server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}