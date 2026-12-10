package monopoly;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.SwingUtilities;

public class Server {

    private static final int SERVER_PORT = 5000;
    private static final int MAX_BACKLOG = 8;
    private static final int MAX_PLAYERS = 8;
    private static final int MAX_REMOTE_CLIENTS = MAX_PLAYERS - 1;
    private final ServerSocket serverSocket;
    private final Set<String> allowedIPs;
    private final Map<String, ClientHandler> clients;
    private final Object clientsLock = new Object();
    private final ExecutorService clientExecutor;
    private volatile boolean running;
    private volatile GameGraphics game;
    private volatile Data latestData;

    public Server(
            InetAddress bindAddress,
            List<String> discoveredIPs) throws IOException {
        if (bindAddress == null) {
            throw new IllegalArgumentException(
                    "Server bind address cannot be null."
            );
        }
        if (discoveredIPs == null) {
            throw new IllegalArgumentException(
                    "Discovered IP list cannot be null."
            );
        }
        this.allowedIPs = new HashSet<>(discoveredIPs);
        this.allowedIPs.remove(bindAddress.getHostAddress());
        this.clients = new ConcurrentHashMap<>();
        this.clientExecutor = Executors.newCachedThreadPool();
        this.serverSocket = new ServerSocket(
                SERVER_PORT,
                MAX_BACKLOG,
                bindAddress
        );
        this.running = false;
    }

    public synchronized void runServerSocket(GameGraphics game) {
        if (this.running) {
            return;
        }
        this.game = game;
        this.running = true;
        Thread acceptThread = new Thread(
                Server.this::acceptConnections,
                "Server-Accept-Thread"
        );
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void acceptConnections() {
        while (this.running && !this.serverSocket.isClosed()) {
            Socket clientSocket = null;
            try {
                clientSocket = this.serverSocket.accept();
                String clientIP = clientSocket
                        .getInetAddress()
                        .getHostAddress();
                if (!this.allowedIPs.contains(clientIP)) {
                    System.out.println(
                            "Rejected unknown IP: " + clientIP
                    );
                    clientSocket.close();
                    continue;
                }
                ClientHandler handler;
                synchronized (this.clientsLock) {
                    if (this.clients.containsKey(clientIP)) {
                        System.out.println(
                                "Duplicate connection rejected: "
                                + clientIP
                        );
                        clientSocket.close();
                        continue;
                    }
                    if (this.clients.size() >= MAX_REMOTE_CLIENTS) {
                        System.out.println(
                                "Server is full. Rejected: " + clientIP
                        );
                        clientSocket.close();
                        continue;
                    }
                    handler = new ClientHandler(
                            this,
                            clientSocket
                    );
                    this.clients.put(clientIP, handler);
                }
                System.out.println(
                        "Accepted client: " + clientIP
                );
                this.clientExecutor.execute(handler);
            } catch (SocketException ex) {
                if (this.running) {
                    System.err.println(
                            "Server socket error: " + ex.getMessage()
                    );
                }
                break;
            } catch (IOException ex) {
                if (this.running) {
                    System.err.println(
                            "Could not accept client: " + ex.getMessage()
                    );
                }
                if (clientSocket != null) {
                    try {
                        clientSocket.close();
                    } catch (IOException closeException) {
                        System.err.println(
                                closeException.getMessage()
                        );
                    }
                }
            }
        }
    }

    protected void onClientReady(ClientHandler handler) {
        /* Data currentData = this.latestData;
        if (currentData != null) {
            try {
                handler.sendData(currentData);
            } catch (IOException ex) {
                System.err.println(
                        "Could not send initial data to "
                        + handler.getClientIP()
                );
                handler.closeConnection();
            }
        } */
        GameGraphics currentGame = this.game;
        if (currentGame != null) {
            SwingUtilities.invokeLater(currentGame::broadcastGameState);
        }
    }

    protected void onDataReceived(final String clientIP, final Data receivedData) {
        SwingUtilities.invokeLater(() -> {
            GameGraphics currentGame = Server.this.game;
            if (currentGame != null) {
                currentGame.setData(clientIP, receivedData);
            }
        });
    }

    public void broadcast(Data data) {
        if (data == null) {
            return;
        }
        this.latestData = data;
        List<ClientHandler> handlers
                = new ArrayList<>(this.clients.values());
        handlers.stream().filter((handler) -> handler.isRunning()).forEachOrdered((handler) -> {
            try {
                handler.sendData(this.latestData);
            } catch (IOException ex) {
                System.err.println("Could not send data to " + handler.getClientIP());
                handler.closeConnection();
            }
        });
    }

    protected void sendDataToClient(String playerIP, Data data) {
        ClientHandler handler = this.clients.get(playerIP);
        if (handler == null) {
            return;
        }
        try {
            handler.sendData(data);
        } catch (IOException ex) {
            System.err.println("Could not send data to " + playerIP);
            handler.closeConnection();
        }
    }

    protected void removeClient(String clientIP, ClientHandler handler) {
        boolean removed = false;
        synchronized (this.clientsLock) {
            if (this.clients.get(clientIP) == handler) {
                this.clients.remove(clientIP);
                removed = true;
            }
        }
        if (removed) {
            System.out.println("Removed client: " + clientIP);
            GameGraphics currentGame = this.game;
            if (currentGame != null) {
                SwingUtilities.invokeLater(currentGame::broadcastGameState);
            }
        }
    }

    public boolean isClientConnected(String clientIP) {
        ClientHandler handler = this.clients.get(clientIP);
        return handler != null && handler.isRunning();
    }

    public int getConnectedClientsCount() {
        return this.clients.size();
    }

    public List<String> getConnectedClients() {
        return Collections.unmodifiableList(
                new ArrayList<>(this.clients.keySet())
        );
    }

    public void closeServer() {
        this.running = false;
        try {
            this.serverSocket.close();
        } catch (IOException ex) {
            System.err.println(
                    "Could not close server socket: "
                    + ex.getMessage()
            );
        }
        this.clients.values().forEach((handler) -> {
            handler.closeConnection();
        });
        this.clients.clear();
        this.clientExecutor.shutdownNow();
        System.out.println("Server closed.");
    }
}
