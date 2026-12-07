package monopoly;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;

public class Client {

    private static final int SERVER_PORT = 5000;
    private static final int CONNECTION_TIMEOUT = 3000;
    private final Socket clientSocket;
    private final Object outputLock = new Object();
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private volatile boolean running;
    private volatile boolean receivingStarted;

    public Client(String serverIPAddress) throws IOException {
        if (serverIPAddress == null || serverIPAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Server IP address cannot be empty.");
        }
        this.clientSocket = new Socket();
        this.clientSocket.connect(
                new InetSocketAddress(serverIPAddress.trim(), SERVER_PORT),
                CONNECTION_TIMEOUT
        );
        this.clientSocket.setTcpNoDelay(true);
        this.clientSocket.setKeepAlive(true);
        this.output = new ObjectOutputStream(
                this.clientSocket.getOutputStream()
        );
        this.output.flush();
        this.input = new ObjectInputStream(
                this.clientSocket.getInputStream()
        );
        this.running = true;
        this.receivingStarted = false;
    }

    public synchronized void runClientSocket(GameGraphics game) {
        if (this.receivingStarted || !this.running) {
            return;
        }
        this.receivingStarted = true;
        Thread receivingThread = new Thread(
                new ReceivingThread(game),
                "Client-Receiving-Thread"
        );
        receivingThread.setDaemon(true);
        receivingThread.start();
    }

    public void sendDataToServer(Data data) throws IOException {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null.");
        }
        if (!this.isConnected()) {
            throw new IOException("Client connection is not available.");
        }
        synchronized (this.outputLock) {
            this.output.reset();
            this.output.writeObject(data);
            this.output.flush();
        }
    }

    public String getLocalIPAddress() {
        return this.clientSocket.getLocalAddress().getHostAddress();
    }

    public String getServerIPAddress() {
        return this.clientSocket.getInetAddress().getHostAddress();
    }

    public boolean isConnected() {
        return this.running
                && this.clientSocket.isConnected()
                && !this.clientSocket.isClosed();
    }

    public void closeConnection() {
        this.running = false;
        try {
            this.clientSocket.close();
        } catch (IOException ex) {
            System.err.println(
                    "Could not close the client connection: "
                    + ex.getMessage()
            );
        }
    }

    private class ReceivingThread implements Runnable {

        private final GameGraphics game;

        private ReceivingThread(GameGraphics game) {
            this.game = game;
        }

        @Override
        public void run() {
            try {
                while (Client.this.running) {
                    Object receivedObject = Client.this.input.readObject();
                    if (receivedObject instanceof Data) {
                        Data receivedData = (Data) receivedObject;
                        this.game.setData(receivedData);
                    }
                }
            } catch (EOFException ex) {
                System.out.println("Server closed the connection.");
            } catch (SocketException ex) {
                if (Client.this.running) {
                    System.err.println(
                            "Connection with server was lost: "
                            + ex.getMessage()
                    );
                }
            } catch (IOException | ClassNotFoundException ex) {
                if (Client.this.running) {
                    System.err.println(
                            "Error receiving data from server: "
                            + ex.getMessage()
                    );
                }
            } finally {
                Client.this.closeConnection();
                this.game.connectionLost();
            }
        }
    }
}
