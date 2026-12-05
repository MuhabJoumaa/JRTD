package monopoly;

import java.net.Socket;

public class Client {

    private final String ip;
    private final Socket socket;

    public Client(String ip, Socket socket) {
        this.ip = ip;
        this.socket = socket;
    }

    public String getIP() {
        return this.ip;
    }

    public Socket getSocket() {
        return this.socket;
    }
}
