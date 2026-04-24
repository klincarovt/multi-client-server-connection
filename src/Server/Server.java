package Server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    static void main(String[] args) throws IOException {

        // The socket is used to establish a connection between the server and the client.
        // It allows for communication between the two parties.
        Socket socket = null;
        
        // Input and output stream readers/writers to read from and write to the client's socket.
        // These will be used to communicate with the client once a connection is established.
        // However they read and write data one character at a time, which can be inefficient for larger messages.
        InputStreamReader inputStreamReader = null;
        OutputStreamWriter outputStreamWriter = null;

        // Encapsulate the input and output streams in BufferedReader and BufferedWriter
        // The Buffers will allow us to read and write larger chunks of data.
        BufferedReader bufferedReader = null;
        BufferedWriter bufferedWriter =null;

        // The ServerSocket is used to listen for incoming client connections on a specific port.
        ServerSocket serverSocket = null;
        // We initialize the ServerSocket to listen on port 1234.
        //  This means that the server will be waiting for clients to connect on this port.
        serverSocket = new ServerSocket(1234);


        // Initial loop to keep the server running and accepting client connections.
        // The server will continuously listen for incoming connections and handle them concurrently using threads.
        // It will create a new socket for each client connection and start a new thread to handle the communication with that client.
        while (true){
            try {
                // One Thread per client connection
                // The server will wait for a client to connect, and then accepts the connection.
                // socket = serverSocket.accept();
                
                // Multiple Threads for multiple clients
                // The server will wait for a client to connect, and then accepts the connection.
                socket = serverSocket.accept();

                // The ClientHandler is responsible for handling the communication with the client in a separate thread
                ClientHandler clientHandler = new ClientHandler(socket); 
                // Finally, it starts a new thread for the ClientHandler to handle the client's communication concurrently
                new Thread(clientHandler).start();

                System.out.println("A new client has connected!");


                // Now that we have a ClientHandler class that handles the communication
                // We can dedicate the responsibility of communicating with the client to the ClientHandler class.
                // This way each Thread will handle its own communication with the client and we can avoid potential
                
                /*
                    // Once a client is connected
                    // We initialize the input and output stream readers/writers to read from and write to the client's socket.
                    inputStreamReader = new InputStreamReader(socket.getInputStream());
                    outputStreamWriter = new OutputStreamWriter(socket.getOutputStream());

                    // Then we encapsulate the input and output streams in BufferedReader and BufferedWriter to read and write larger chunks of data.
                    bufferedReader = new BufferedReader(inputStreamReader);
                    bufferedWriter = new BufferedWriter(outputStreamWriter);

                    // The second loop is to communicate with the client (once a connection is established).
                    // It reads messages from the client, and send responses back to the client.

    
                    //   while (true){

                    //       // Read a message from the client using the BufferedReader.
                    //       String messageFromClient = bufferedReader.readLine();
                    //       System.out.println("Client: " + messageFromClient);

                    //       // Send a response back to the client using the BufferedWriter.
                    //       bufferedWriter.write("Message Received!");
                    //       // We add a new line after the response to indicate the end of the message
                    //       bufferedWriter.newLine();
                    //       // We flush the BufferedWriter to ensure that the message is sent to the client immediately.
                    //       bufferedWriter.flush();

                    //       // If the client sends "BYE", we break the loop and close the connection with the client.
                    //       if(messageFromClient.equalsIgnoreCase("BYE")) break;

                    //   }
                
                */

                // After the communication with the client is done
                // We close the socket and all the readers/writers to free up resources.
                
                // Now that we have a ClientHandler class that handles the communication
                // We can dedicate the responsibility of closing the socket and readers/writers to the ClientHandler class.
                // This way each Thread will handle its own resources and we can avoid potential issues with multiple threads trying to close the same resources.

                // socket.close();
                //inputStreamReader.close();
                //outputStreamWriter.close();
                //bufferedWriter.close();
                //bufferedReader.close();
                //System.out.println("Connection with client closed!");

            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
    }
}
