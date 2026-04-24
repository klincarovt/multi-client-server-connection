# ClientServerApp — Java Socket Communication

A simple Java application demonstrating a TCP client-server connection over sockets. The server listens for a client to connect, receives messages, and echoes back an acknowledgement until the client sends `BYE`.

---

## Requirements

- **Java 25** (`java -version` to confirm)

## Running the App

Compile from the project root:

```bash
javac -d out src/Server/Server.java src/Server/ClientHandler.java src/Client/Client.java
```

Run the server (in one terminal):

```bash
java -cp out Server.Server
```

Run a client (in another terminal — open multiple for multi-client testing):

```bash
java -cp out Client.Client
```

---

## How It Works

1. Start `Server.java` — it binds to port `1234` and waits.
2. Start `Client.java` — it connects and prompts you to type messages.
3. The server prints each message and replies `"Message Received!"`.
4. Type `BYE` to close the connection; the server loops back and waits for the next client.

---

## Core Concepts

### What is a Socket?
A **socket** is one endpoint of a two-way communication link between two programs running on a network. Think of it as a phone — one side calls (the client), the other answers (the server). Java's `Socket` and `ServerSocket` classes wrap this TCP connection.

### What Does a Socket Server Need?
- A **`ServerSocket`** bound to a port — this is the listening phone line (`new ServerSocket(1234)`).
- A call to **`.accept()`** — this blocks until a client connects, then returns a `Socket` for that specific client.
- The port must be open and not already in use.

### What Does a Socket Client Need?
- The **host address** (IP or hostname) of the server — `"localhost"` here.
- The **port number** the server is listening on — `1234` here.
- A **`Socket`** constructed with those two values (`new Socket("localhost", 1234)`).

### What Are Input/Output Stream Readers?
Sockets communicate in raw bytes. `InputStreamReader` and `OutputStreamWriter` wrap the socket's byte streams and convert them to characters using a charset (UTF-8 by default). In short these read input/output byte-by-byte or character-by-character, for example a word "one" is read "o"-"n"-"e"

| Class | Direction | Role |
|---|---|---|
| `InputStreamReader` | Incoming bytes → chars | Reads data arriving from the other side |
| `OutputStreamWriter` | Chars → outgoing bytes | Writes data to send to the other side |

### What Are Buffered Stream Readers/Writers?
Reading and writing one character at a time is slow. **`BufferedReader`** and **`BufferedWriter`** wrap the stream readers/writers and add an internal memory buffer so data is read/written in chunks.

- **`BufferedReader.readLine()`** — reads a full line of text at once, blocking until a newline (`\n`) arrives.
- **`BufferedWriter.write()`** + **`.newLine()`** + **`.flush()`** — stages a line in the buffer, appends a line terminator, then forces it out over the network immediately.

Without `.flush()` the data can sit in the buffer indefinitely and the other side never receives it.

---

## Threads & Multi-Client Support

The original single-client server blocked on the inner message loop — while one client was connected, no other client could get through. To support multiple clients simultaneously we introduce **threads**.

### What is a Thread?
A **thread** is an independent path of execution inside a program. By default every Java program runs on one thread (the main thread). You can spin up additional threads to run code concurrently — each thread gets its own call stack and runs independently of the others.

In this app, the main thread's only job is to accept incoming connections. Each accepted client is handed off to a new thread so the main thread is immediately free to call `.accept()` again.

```
Main Thread                 Thread A (Client A)
───────────                 ───────────────────
serverSocket.accept() ──→   ClientHandler.run() — read/write loop
serverSocket.accept() ──→   ClientHandler.run() — read/write loop  (Thread B)
serverSocket.accept() ──→   ...
```

### What is the `Runnable` Interface?
`Runnable` is a built-in Java interface with a single method:

```java
public void run();
```

It represents a **task** that a thread can execute. By implementing `Runnable` in `ClientHandler`, we define what that thread should do — handle one client's read/write loop. We then pass the `ClientHandler` instance to a `Thread` and call `.start()`:

```java
Socket socket = serverSocket.accept();
new Thread(new ClientHandler(socket)).start();
```

- `new ClientHandler(socket)` — creates the task, owns the socket
- `new Thread(...)` — wraps it in a thread
- `.start()` — tells the JVM to begin executing `run()` on a new thread; returns immediately so the main thread loops back to `.accept()`

### What is `ClientHandler`?
`ClientHandler` implements `Runnable` and owns everything needed for one client session:

| Responsibility | Detail |
|---|---|
| Holds the `Socket` | Passed in via constructor |
| Opens streams | `BufferedReader` / `BufferedWriter` from the socket |
| Runs the message loop | Reads lines, writes responses, until `BYE` or disconnect |
| Cleans up | try-with-resources closes socket and streams automatically |

Because each `ClientHandler` instance has its own socket and its own streams, multiple clients never share state — no race conditions.

---

## When You Do Need a Queue

This echo server doesn't need a queue because every `ClientHandler` is fully independent. But as soon as threads need to **hand work to each other**, a queue becomes necessary.

### The Rule
> If two threads must share data or pass work between each other, use a queue as the hand-off point.

### Use Case 1 — Restricted API (e.g. Unity's TestBridge)
Some APIs can only be called from a specific thread. In Unity, all game object manipulation must happen on the **main thread**. But the TCP listener runs on a **background thread**.

Without a queue, calling Unity's API from the background thread crashes the app.

```
Background Thread                    Main Thread (Update)
─────────────────                    ────────────────────
accept connection                    
read command                         
put command in queue   ──queue──→    take command out
go back to listening                 call Unity API safely
                                     send response back
```

`ConcurrentQueue` is used here because it is safe to write from one thread and read from another simultaneously.

### Use Case 2 — Chat Room / Broadcast
If clients need to talk to each other (e.g. a chat room), one client's `ClientHandler` thread needs to send a message to all other `ClientHandler` threads. A shared `BlockingQueue` acts as the message bus:

```
ClientHandler A  ──→  BlockingQueue  ──→  Worker Thread  ──→  ClientHandler B
                                                          ──→  ClientHandler C
```

Without a queue, multiple threads writing to each other's streams simultaneously would cause garbled output or crashes.

### Summary

| Scenario | Queue Needed? | Why |
|---|---|---|
| Each client is independent (echo server) | No | No shared state between threads |
| Background thread must pass work to a restricted thread | Yes | Only one thread is allowed to call the API |
| One client's message must reach all other clients | Yes | Multiple threads share a single output channel |
