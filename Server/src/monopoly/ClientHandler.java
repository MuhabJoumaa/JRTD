package monopoly;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

public class ClientHandler implements Runnable {

    private final Server server;
    private final Socket socket;
    private final String clientIP;
    private final Object outputLock = new Object();
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private volatile boolean running = true;

    public ClientHandler(Server server, Socket socket) {
        this.server = server;
        this.socket = socket;
        this.clientIP = socket.getInetAddress().getHostAddress();
    }

    @Override
    public void run() {
        try {
            this.socket.setTcpNoDelay(true);
            this.socket.setKeepAlive(true);
            this.output = new ObjectOutputStream(
                    this.socket.getOutputStream()
            );
            this.output.flush();
            this.input = new ObjectInputStream(
                    this.socket.getInputStream()
            );
            this.server.onClientReady(this);
            while (this.running) {
                Object receivedObject = this.input.readObject();
                if (receivedObject instanceof Data) {
                    Data receivedData = (Data) receivedObject;
                    this.server.onDataReceived(
                            this.clientIP,
                            receivedData
                    );
                }
            }
        } catch (EOFException ex) {
            System.out.println(
                    "Client disconnected: " + this.clientIP
            );
        } catch (SocketException ex) {
            if (this.running) {
                System.out.println(
                        "Socket connection lost: " + this.clientIP
                );
            }
        } catch (IOException | ClassNotFoundException ex) {
            System.err.println(
                    "Communication error with "
                    + this.clientIP + ": " + ex.getMessage()
            );
        } finally {
            this.closeConnection();
            this.server.removeClient(this.clientIP, this);
        }
    }

    public void sendData(Data data) throws IOException {
        if (!this.running || this.output == null) {
            throw new IOException(
                    "Client connection is not ready."
            );
        }
        synchronized (this.outputLock) {
            this.output.reset();
            this.output.writeObject(data);
            this.output.flush();
        }
    }

    public String getClientIP() {
        return this.clientIP;
    }

    public Socket getSocket() {
        return this.socket;
    }

    public boolean isRunning() {
        return this.running && !this.socket.isClosed();
    }

    public void closeConnection() {
        this.running = false;
        try {
            this.socket.close();
        } catch (IOException ex) {
            System.err.println(
                    "Could not close connection with "
                    + this.clientIP
            );
        }
    }
}
