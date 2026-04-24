package Server;

import java.io.*;
import java.net.Socket;

// This class is responsible for handling the communication with a single client in a separate thread.
public class ClientHandler implements Runnable {

    // We declare a private final Socket variable to hold the client's socket connection.
    // This will allow us to communicate with the client.
    private final Socket socket;

    // We also declare private BufferedReader and BufferedWriter variables to read from and write to the client's socket.
    // These will be dedicated to this client.
    private BufferedReader reader;
    private BufferedWriter writer;

    // On each client connection, we initialize the ClientHandler with the client's socket.
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    // The run method comes from the Runnable interface and is executed when the thread starts.
    // When new Thread(clientHandler).start() is called in the Server class
    // It will call this run method to handle the client's communication concurrently.
    @Override
    public void run() {
        // Placeholder for the message received from the client.
        String message;
        try {
            // We initialize the BufferedReader and BufferedWriter with the client's socket.
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            // We create a while loop to continuously read messages from the client until the client disconnects 
            while ((message = reader.readLine()) != null) {
                // We print the message received from the client.
                System.out.println("Client: " + message);

                // We write a response back to the client using the BufferedWriter.
                writer.write("Message Received!");
                writer.newLine();
                writer.flush();

                // In case the client sends "BYE", we break the loop and close the connection.
                if (message.equalsIgnoreCase("BYE")) break;
            }
        } catch (IOException e) {
            System.out.println("Client disconnected.");
        } finally {
            // Finally, we close all the resources.
            closeAll();
        }
    }

    private void closeAll() {
        // When closeAll is called, we attempt to close the reader, writer, and socket.
        // We use try-catch blocks to handle potential IOExceptions that may occur during closing.
        try { if (reader != null) reader.close(); } catch (IOException ignored) {}
        try { if (writer != null) writer.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        System.out.println("Connection with client closed!");
    }
}
