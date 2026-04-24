package Client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {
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
        BufferedWriter bufferedWriter = null;

        // Finally we initialize a Scanner to read user input from the command line, which will be used to send messages to the server.
        Scanner scanner = null;

        // First we need a try-catch block to handle potential IOExceptions that may occur when trying to connect to the server and communicate with it.
        try {
            // We initialize the socket to connect to the server at "localhost" on port 1234.
            socket = new Socket("localhost", 1234);

            // Once a connection is established
            // We initialize the input and output stream readers/writers to read from and write to the client's socket.
            inputStreamReader = new InputStreamReader(socket.getInputStream());
            outputStreamWriter = new OutputStreamWriter(socket.getOutputStream());
            
            // Then we encapsulate the input and output streams in BufferedReader and BufferedWriter to read and write larger chunks of data.
            bufferedReader = new BufferedReader(inputStreamReader);
            bufferedWriter = new BufferedWriter(outputStreamWriter);

            // Finally we initialize a Scanner to read user input from the command line, which will be used to send messages to the server.
            scanner = new Scanner(System.in);

            System.out.println("Connected to the server!");

            // Once the client is connected to the server, we enter a loop where we can send messages to the server and wait for responses.
            while (true) {

                System.out.print("Enter a message to send to the server: ");

                // We read a message from the command line input using the Scanner and store it in the variable messageToSend.
                String messageToSend = scanner.nextLine();

                // We write the message to the BufferedWriter, which sends it to the server through the socket connection.
                bufferedWriter.write(messageToSend); // Write Message to Buffer
                bufferedWriter.newLine(); // Add a new line because BufferWriter doesn't.
                bufferedWriter.flush(); // Flushes stream when buffer is full (done writing characters)

                // And then we read the response from the server using the BufferedReader and print it to the console.
                System.out.println("Server: " + bufferedReader.readLine());

                if (messageToSend.equalsIgnoreCase("BYE")) break;

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {

            // In the finally block, we close all the resources (socket, readers/writers, scanner) to free up system resources and avoid potential memory leaks.
            if (socket != null) socket.close();
            if (inputStreamReader != null) inputStreamReader.close();
            if (outputStreamWriter != null) outputStreamWriter.close();
            if (bufferedReader != null) bufferedReader.close();
            if (bufferedWriter != null) bufferedWriter.close();
        }
        // Once the connection is close we also close the Scanner to free up resources.
        scanner.close();
        System.out.println("Connection to server has been closed!");

    }
}
