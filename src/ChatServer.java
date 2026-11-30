import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final int PORT = 6000;
    // Set to store active client handlers for broadcasting
    private static Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        System.out.println("Chat Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                // Listen for a new connection
                Socket socket = serverSocket.accept();
                System.out.println("New user connected: " + socket);

                // Create a handler for this specific client and start its thread
                ClientHandler handler = new ClientHandler(socket);
                clientHandlers.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    // Broadcasts a message to all connected clients
    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clientHandlers) {
            for (ClientHandler handler : clientHandlers) {
                // We send the message to everyone
                handler.sendMessage(message);
            }
        }
    }

    // Removes a client from the list when they disconnect
    public static void removeClient(ClientHandler handler) {
        clientHandlers.remove(handler);
    }
}

/**
 * Handles communication for a single client connection.
 */
class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String userId;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // The first message from client is their User ID/Username
            userId = in.readLine();
            ChatServer.broadcast("User [" + userId + "] has joined the chat!", this);

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("/quit")) break;
                ChatServer.broadcast("[" + userId + "]: " + message, this);
            }
        } catch (IOException e) {
            System.out.println("Connection lost with " + userId);
        } finally {
            try {
                ChatServer.removeClient(this);
                ChatServer.broadcast("User [" + userId + "] has left.", this);
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}