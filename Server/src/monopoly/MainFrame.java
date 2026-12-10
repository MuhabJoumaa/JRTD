package monopoly;

import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class MainFrame extends javax.swing.JFrame implements PlayersScanning {

    private static final int MAX_PLAYERS = 8;
    private static final int SCAN_TIMEOUT = 400;
    private static final int SCAN_THREADS = 32;
    private static final int MAX_SUBNET_HOSTS = 4094;
    private static final int SCAN_INTERVAL = 10000;
    private static final long SCAN_BATCH_TIMEOUT = 8000L;
    private final List<String> ipAddresses;
    private String hostIPAddress;
    private String nickname;
    private Timer scanningPlayersTimer;
    private InetAddress serverIPAddress;
    private volatile Server server;
    private TimerTask scanningPlayersTask;
    private final File dbPath
            = new File("Res/JustRollTheDice_DB.db");
    private final String url
            = "jdbc:sqlite:" + this.dbPath.getAbsolutePath();
    private final SQLiteDatabase db;
    private volatile boolean isTimerRunning;
    private volatile boolean gameStarting;
    private InetAddress subnetNetworkAddress;
    private InetAddress subnetBroadcastAddress;
    private int subnetPrefixLength;
    private final AtomicBoolean scanInProgress = new AtomicBoolean(false);
    private final ExecutorService scanCoordinator
            = Executors.newSingleThreadExecutor();
    private final ExecutorService scanWorkers
            = Executors.newFixedThreadPool(SCAN_THREADS);

    public MainFrame() {
        this.ipAddresses = Collections.synchronizedList(
                new ArrayList<>(MAX_PLAYERS)
        );
        this.initComponents();
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evt) {
                MainFrame.this.closeApp();
            }
        });
        this.setIconImage(
                new ImageIcon(
                        new File("Images/icon.png").getAbsolutePath()
                ).getImage()
        );
        this.db = new SQLiteDatabase(this.url);
        this.isTimerRunning = false;
        this.gameStarting = false;
        this.scanForPlayersConnected();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        title = new javax.swing.JLabel();
        start = new javax.swing.JButton();
        exit = new javax.swing.JButton();
        playersLabel = new javax.swing.JLabel();
        stopTimer = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        playersTextArea = new javax.swing.JTextArea();
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Just Roll The Dice");
        setBackground(new java.awt.Color(0, 250, 0));
        setLocationByPlatform(true);
        setResizable(false);
        title.setBackground(new java.awt.Color(250, 0, 0));
        title.setFont(new java.awt.Font("Times New Roman", 0, 36));
        title.setForeground(new java.awt.Color(255, 255, 255));
        title.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        title.setText("Just Roll The Dice");
        title.setBorder(
                javax.swing.BorderFactory.createLineBorder(
                        new java.awt.Color(255, 255, 255), 2
                )
        );
        title.setCursor(
                new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR)
        );
        title.setOpaque(true);
        start.setBackground(new java.awt.Color(0, 0, 0));
        start.setFont(new java.awt.Font("Times New Roman", 0, 24));
        start.setForeground(new java.awt.Color(255, 255, 255));
        start.setText("Start");
        start.setActionCommand("Start");
        start.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 255, 255), 1, true
                )
        );
        start.setCursor(
                new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR)
        );
        start.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                startMouseEntered(evt);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                startMouseExited(evt);
            }
        });
        start.addActionListener(this::startActionPerformed);
        exit.setBackground(new java.awt.Color(0, 0, 0));
        exit.setFont(new java.awt.Font("Times New Roman", 0, 24));
        exit.setForeground(new java.awt.Color(255, 255, 255));
        exit.setText("Exit");
        exit.setActionCommand("Exit");
        exit.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 255, 255), 1, true
                )
        );
        exit.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                exitMouseEntered(evt);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                exitMouseExited(evt);
            }
        });
        exit.addActionListener(this::exitActionPerformed);
        playersLabel.setBackground(new java.awt.Color(0, 0, 0));
        playersLabel.setFont(new java.awt.Font("Times New Roman", 0, 12));
        playersLabel.setForeground(new java.awt.Color(255, 255, 255));
        playersLabel.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );
        playersLabel.setText("Players");
        playersLabel.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 255, 255), 1, true
                )
        );
        playersLabel.setOpaque(true);
        playersLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                playersLabelMouseEntered(evt);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                playersLabelMouseExited(evt);
            }
        });
        stopTimer.setBackground(new java.awt.Color(0, 0, 0));
        stopTimer.setFont(new java.awt.Font("Times New Roman", 0, 12));
        stopTimer.setForeground(new java.awt.Color(255, 255, 255));
        stopTimer.setText("Stop Scanning");
        stopTimer.setActionCommand("Stop scanning");
        stopTimer.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 255, 255), 1, true
                )
        );
        stopTimer.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                stopTimerMouseEntered(evt);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                stopTimerMouseExited(evt);
            }
        });
        stopTimer.addActionListener(this::stopTimerActionPerformed);
        playersTextArea.setBackground(new java.awt.Color(0, 0, 0));
        playersTextArea.setColumns(20);
        playersTextArea.setFont(
                new java.awt.Font("Times New Roman", 0, 14)
        );
        playersTextArea.setForeground(new java.awt.Color(255, 255, 255));
        playersTextArea.setRows(5);
        playersTextArea.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 0, 0), 3, true
                )
        );
        jScrollPane2.setViewportView(playersTextArea);
        playersTextArea.getAccessibleContext().setAccessibleName("");
        javax.swing.GroupLayout layout
                = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGroup(
                        layout.createSequentialGroup()
                                .addGroup(
                                        layout.createParallelGroup(
                                                javax.swing.GroupLayout.Alignment.LEADING
                                        ).addGroup(
                                                layout.createSequentialGroup()
                                                        .addGap(114, 114, 114)
                                                        .addComponent(
                                                                title,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                440,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                                        .addGap(0, 134, Short.MAX_VALUE)
                                        ).addGroup(
                                                layout.createSequentialGroup()
                                                        .addGap(189, 189, 189)
                                                        .addGroup(
                                                                layout.createParallelGroup(
                                                                        javax.swing.GroupLayout.Alignment.TRAILING
                                                                ).addComponent(
                                                                        exit,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                        300,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                                                ).addComponent(
                                                                        start,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                        300,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                                                )
                                                        )
                                                        .addPreferredGap(
                                                                javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                Short.MAX_VALUE
                                                        )
                                                        .addGroup(
                                                                layout.createParallelGroup(
                                                                        javax.swing.GroupLayout.Alignment.LEADING,
                                                                        false
                                                                ).addComponent(
                                                                        playersLabel,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        Short.MAX_VALUE
                                                                ).addComponent(
                                                                        stopTimer,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        160,
                                                                        Short.MAX_VALUE
                                                                ).addComponent(
                                                                        jScrollPane2,
                                                                        javax.swing.GroupLayout.Alignment.TRAILING,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                        0,
                                                                        Short.MAX_VALUE
                                                                )
                                                        )
                                        )
                                )
                                .addContainerGap()
                )
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGroup(
                        layout.createSequentialGroup()
                                .addGap(47, 47, 47)
                                .addComponent(
                                        title,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        101,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        39,
                                        Short.MAX_VALUE
                                )
                                .addGroup(
                                        layout.createParallelGroup(
                                                javax.swing.GroupLayout.Alignment.LEADING
                                        ).addGroup(
                                                javax.swing.GroupLayout.Alignment.TRAILING,
                                                layout.createSequentialGroup()
                                                        .addComponent(
                                                                start,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                40,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                                        .addGap(62, 62, 62)
                                                        .addComponent(
                                                                exit,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                40,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                        ).addGroup(
                                                javax.swing.GroupLayout.Alignment.TRAILING,
                                                layout.createSequentialGroup()
                                                        .addComponent(
                                                                playersLabel,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                26,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                                        .addGap(19, 19, 19)
                                                        .addComponent(
                                                                jScrollPane2,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                166,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                        )
                                )
                                .addGap(19, 19, 19)
                                .addComponent(
                                        stopTimer,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        26,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(6, 6, 6)
                )
        );
        pack();
    }

    private void startActionPerformed(java.awt.event.ActionEvent evt) {
        if (this.gameStarting) {
            return;
        }
        List<String> discoveredIPs = this.getIpAddressesArrayList();
        if (discoveredIPs.size() < 2) {
            JOptionPane.showMessageDialog(
                    this,
                    "At least two players must be connected to start the game. Wait for others",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        this.nickname = JOptionPane.showInputDialog(this, "Enter your player's nickname");
        if (this.nickname == null) {
            return;
        }
        this.nickname = this.nickname.trim();
        if (this.nickname.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid nickname.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        this.gameStarting = true;
        this.start.setEnabled(false);
        this.stopTimer();
        this.startServerThreadInBackground(this.serverIPAddress, this.hostIPAddress, discoveredIPs);
    }

    private void startServerThreadInBackground(
            final InetAddress serverIPAddress,
            final String hostIPAddress,
            final List<String> discoveredIPs) {
        SwingWorker<Server, Void> worker = new SwingWorker<Server, Void>() {
            @Override
            protected Server doInBackground() throws Exception {
                return new Server(
                        serverIPAddress,
                        discoveredIPs
                );
            }
            @Override
            protected void done() {
                try {
                    MainFrame.this.server = this.get();
                    GameGraphics game = MainFrame.this.displayTheGame(
                            hostIPAddress,
                            MainFrame.this.server,
                            discoveredIPs,
                            MainFrame.this.db,
                            MainFrame.this.nickname
                    );
                    MainFrame.this.setVisible(false);
                    MainFrame.this.dispose();
                    game.setVisible(true);
                    game.runTimer();
                    MainFrame.this.server.runServerSocket(game);
                    game.broadcastGameState();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    Logger.getLogger(MainFrame.class.getName())
                            .log(Level.SEVERE, null, ex);
                    MainFrame.this.handleServerStartError(ex);
                } catch (ExecutionException | RuntimeException ex) {
                    Logger.getLogger(MainFrame.class.getName())
                            .log(Level.SEVERE, null, ex);
                    MainFrame.this.handleServerStartError(ex);

                }
            }
        };
        worker.execute();
    }

    private void handleServerStartError(Exception ex) {
        this.gameStarting = false;
        this.start.setEnabled(true);
        JOptionPane.showMessageDialog(
                this,
                "Could not start the server:\n" + ex.getMessage(),
                "Server Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private GameGraphics displayTheGame(
            String hostIPAddress,
            Server server,
            List<String> ipAddresses,
            SQLiteDatabase db,
            String nickname) {
        return new GameGraphics(
                hostIPAddress,
                server,
                ipAddresses,
                db,
                nickname
        );
    }

    private void closeApp() {
        this.stopTimer();
        if (this.server != null) {
            this.server.closeServer();
        }
        this.db.closeConnection();
        this.dispose();
        System.exit(0);
    }

    private void exitActionPerformed(java.awt.event.ActionEvent evt) {
        this.closeApp();
    }

    private void stopTimerActionPerformed(java.awt.event.ActionEvent evt) {
        this.stopTimer.setBackground(Color.RED);
        this.stopTimer.setEnabled(false);
        this.stopTimer();
    }

    private void startMouseEntered(java.awt.event.MouseEvent evt) {
        this.start.setBackground(Color.RED);
    }

    private void startMouseExited(java.awt.event.MouseEvent evt) {
        this.start.setBackground(Color.BLACK);
    }

    private void exitMouseEntered(java.awt.event.MouseEvent evt) {
        this.exit.setBackground(Color.RED);
    }

    private void exitMouseExited(java.awt.event.MouseEvent evt) {
        this.exit.setBackground(Color.BLACK);
    }

    private void playersLabelMouseEntered(java.awt.event.MouseEvent evt) {
        this.playersLabel.setBackground(Color.RED);
    }

    private void playersLabelMouseExited(java.awt.event.MouseEvent evt) {
        this.playersLabel.setBackground(Color.BLACK);
    }

    private void stopTimerMouseEntered(java.awt.event.MouseEvent evt) {
        this.stopTimer.setBackground(Color.RED);
    }

    private void stopTimerMouseExited(java.awt.event.MouseEvent evt) {
        this.stopTimer.setBackground(Color.BLACK);
    }

    private void scanForPlayersConnected() {
        try {
            NetworkConfiguration configuration
                    = this.findNetworkConfiguration();
            this.serverIPAddress = configuration.address;
            this.hostIPAddress = this.serverIPAddress.getHostAddress();
            this.subnetNetworkAddress = configuration.networkAddress;
            this.subnetBroadcastAddress = configuration.broadcastAddress;
            this.subnetPrefixLength = configuration.prefixLength;
            long hostCount = this.getSubnetHostCount();
            if (hostCount <= 0L || hostCount > MAX_SUBNET_HOSTS) {
                throw new IllegalStateException(
                        "The selected network contains " + hostCount
                        + " possible host addresses. This scanner supports up to "
                        + MAX_SUBNET_HOSTS + " addresses."
                );
            }
            synchronized (this.ipAddresses) {
                this.ipAddresses.clear();
                this.ipAddresses.add(this.hostIPAddress);
            }
            this.playersTextArea.append(
                    this.hostIPAddress + " (Server, /"
                    + this.subnetPrefixLength + ")\n\n"
            );
        } catch (SocketException | UnknownHostException
                | IllegalStateException ex) {
            Logger.getLogger(MainFrame.class.getName())
                    .log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(
                    this,
                    "Could not determine a suitable local network interface.\n"
                    + ex.getMessage(),
                    "Network Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        this.isTimerRunning = true;
        this.scanningPlayersTimer = new Timer(
                "MainFrame-PlayersScanner",
                true
        );
        this.scanningPlayersTask
                = this.scanningPlayersTask(this.hostIPAddress);
        this.scanningPlayersTimer.scheduleAtFixedRate(
                this.scanningPlayersTask,
                100L,
                SCAN_INTERVAL
        );
    }

    private NetworkConfiguration findNetworkConfiguration()
            throws SocketException, UnknownHostException {
        Enumeration<NetworkInterface> interfaces
                = NetworkInterface.getNetworkInterfaces();
        List<NetworkConfiguration> candidates
                = new ArrayList<>();
        while (interfaces != null && interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();
            if (!networkInterface.isUp()
                    || networkInterface.isLoopback()
                    || networkInterface.isVirtual()
                    || this.isVirtualInterfaceName(networkInterface)) {
                continue;
            }
            for (InterfaceAddress interfaceAddress
                    : networkInterface.getInterfaceAddresses()) {
                InetAddress address = interfaceAddress.getAddress();
                short prefixLength = interfaceAddress.getNetworkPrefixLength();
                if (!(address instanceof Inet4Address)
                        || address.isAnyLocalAddress()
                        || address.isLoopbackAddress()
                        || address.isLinkLocalAddress()
                        || address.isMulticastAddress()
                        || prefixLength < 1
                        || prefixLength > 30) {
                    continue;
                }
                int ip = this.ipv4ToInt(address);
                int mask = this.prefixToMask(prefixLength);
                int network = ip & mask;
                int broadcast = network | ~mask;
                InetAddress networkAddress
                        = InetAddress.getByAddress(this.intToIPv4(network));
                InetAddress broadcastAddress
                        = InetAddress.getByAddress(this.intToIPv4(broadcast));
                candidates.add(new NetworkConfiguration(
                        (Inet4Address) address,
                        networkAddress,
                        broadcastAddress,
                        prefixLength,
                        this.getInterfaceScore(networkInterface, address)
                ));
            }
        }
        if (candidates.isEmpty()) {
            throw new UnknownHostException(
                    "No active, suitable IPv4 network interface was found."
            );
        }
        Collections.sort(candidates, (first, second)
                -> Integer.compare(second.score, first.score));
        return candidates.get(0);
    }

    private boolean isVirtualInterfaceName(NetworkInterface networkInterface) {
        String name = networkInterface.getName() == null
                ? "" : networkInterface.getName().toLowerCase(Locale.ROOT);
        String displayName = networkInterface.getDisplayName() == null
                ? "" : networkInterface.getDisplayName().toLowerCase(Locale.ROOT);
        String combined = name + " " + displayName;
        String[] virtualMarkers = {
            "virtualbox", "vbox", "vmware", "vmnet", "docker",
            "hyper-v", "hyperv", "virtual", "host-only", "host only",
            "veth", "wsl", "loopback", "tap", "tun", "bridge"
        };
        for (String marker : virtualMarkers) {
            if (combined.contains(marker)) {
                return true;
            }
        }
        return false;
    }

    private int getInterfaceScore(
            NetworkInterface networkInterface,
            InetAddress address) {
        int score = 0;
        if (address.isSiteLocalAddress()) {
            score += 100;
        }
        String name = (networkInterface.getName() + " "
                + networkInterface.getDisplayName()).toLowerCase(Locale.ROOT);
        if (name.contains("wi-fi") || name.contains("wifi")
                || name.contains("wireless") || name.contains("wlan")
                || name.contains("ethernet") || name.contains("eth")) {
            score += 20;
        }
        return score;
    }

    private int ipv4ToInt(InetAddress address) {
        byte[] bytes = address.getAddress();
        return ((bytes[0] & 0xFF) << 24)
                | ((bytes[1] & 0xFF) << 16)
                | ((bytes[2] & 0xFF) << 8)
                | (bytes[3] & 0xFF);
    }

    private byte[] intToIPv4(int address) {
        return new byte[]{
            (byte) ((address >>> 24) & 0xFF),
            (byte) ((address >>> 16) & 0xFF),
            (byte) ((address >>> 8) & 0xFF),
            (byte) (address & 0xFF)
        };
    }

    private int prefixToMask(int prefixLength) {
        return prefixLength == 0 ? 0 : (int) (0xFFFFFFFFL << (32 - prefixLength));
    }

    private long getSubnetHostCount() {
        int network = this.ipv4ToInt(this.subnetNetworkAddress);
        int broadcast = this.ipv4ToInt(this.subnetBroadcastAddress);
        return ((long) broadcast - (long) network) - 1L;
    }

    @Override
    public TimerTask scanningPlayersTask(final String ignored) {
        return new TimerTask() {
            @Override
            public void run() {
                MainFrame.this.scanForPlayers();
            }
        };
    }

    @Override
    public void scanForPlayers(String ignored) {
        this.scanForPlayers();
    }

    private void scanSubnetInBackground() {
        if (!this.isTimerRunning || this.gameStarting
                || !this.scanInProgress.compareAndSet(false, true)) {
            return;
        }
        this.scanCoordinator.execute(() -> {
            try {
                List<Callable<String>> tasks
                        = new ArrayList<>();
                int firstHost = this.ipv4ToInt(this.subnetNetworkAddress) + 1;
                int lastHost = this.ipv4ToInt(this.subnetBroadcastAddress) - 1;
                for (int current = firstHost; current <= lastHost; current++) {
                    final String candidateIP
                            = InetAddress.getByAddress(this.intToIPv4(current))
                                    .getHostAddress();
                    if (candidateIP.equals(this.hostIPAddress)
                            || this.containsIPAddress(candidateIP)) {
                        continue;
                    }
                    tasks.add(() -> {
                        if (!MainFrame.this.isTimerRunning
                                || MainFrame.this.gameStarting) {
                            return null;
                        }
                        InetAddress candidate
                                = InetAddress.getByName(candidateIP);
                        return candidate.isReachable(SCAN_TIMEOUT)
                                ? candidateIP : null;
                    });
                }
                List<Future<String>> results = this.scanWorkers.invokeAll(
                        tasks,
                        SCAN_BATCH_TIMEOUT,
                        TimeUnit.MILLISECONDS
                );
                for (Future<String> result : results) {
                    if (!this.isTimerRunning || this.gameStarting) {
                        break;
                    }
                    if (result.isCancelled()) {
                        continue;
                    }
                    String discoveredIP;
                    try {
                        discoveredIP = result.get();
                    } catch (ExecutionException ex) {
                        continue;
                    }
                    if (discoveredIP != null) {
                        this.addDiscoveredIPAddress(discoveredIP);
                    }
                    synchronized (this.ipAddresses) {
                        if (this.ipAddresses.size() >= MAX_PLAYERS) {
                            break;
                        }
                    }
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } catch (IOException ex) {
                Logger.getLogger(MainFrame.class.getName())
                        .log(Level.FINE, null, ex);
            } finally {
                this.scanInProgress.set(false);
            }
        });
    }

    private void addDiscoveredIPAddress(final String playerIPAddress) {
        boolean added = false;
        synchronized (this.ipAddresses) {
            if (this.ipAddresses.size() < MAX_PLAYERS
                    && !this.ipAddresses.contains(playerIPAddress)) {
                this.ipAddresses.add(playerIPAddress);
                added = true;
            }
        }
        if (added) {
            SwingUtilities.invokeLater(() -> {
                if (!MainFrame.this.gameStarting) {
                    MainFrame.this.playersTextArea.append(
                            playerIPAddress + "\n\n"
                    );
                }
            });
        }
    }

    private boolean containsIPAddress(String ipAddress) {
        synchronized (this.ipAddresses) {
            return this.ipAddresses.contains(ipAddress);
        }
    }

    public List<String> getIpAddressesArrayList() {
        synchronized (this.ipAddresses) {
            return new ArrayList<>(this.ipAddresses);
        }
    }

    private void stopTimer() {
        this.isTimerRunning = false;
        if (this.scanningPlayersTask != null) {
            this.scanningPlayersTask.cancel();
            this.scanningPlayersTask = null;
        }
        if (this.scanningPlayersTimer != null) {
            this.scanningPlayersTimer.cancel();
            this.scanningPlayersTimer.purge();
            this.scanningPlayersTimer = null;
        }
        this.scanCoordinator.shutdownNow();
        this.scanWorkers.shutdownNow();
    }

    @Override
    public void scanForPlayers() {
        this.scanSubnetInBackground();
    }

    @Override
    public TimerTask scanningPlayersTask() {
        return null;
    }

    private static final class NetworkConfiguration {

        private final Inet4Address address;
        private final InetAddress networkAddress;
        private final InetAddress broadcastAddress;
        private final int prefixLength;
        private final int score;

        private NetworkConfiguration(
                Inet4Address address,
                InetAddress networkAddress,
                InetAddress broadcastAddress,
                int prefixLength,
                int score) {
            this.address = address;
            this.networkAddress = networkAddress;
            this.broadcastAddress = broadcastAddress;
            this.prefixLength = prefixLength;
            this.score = score;
        }
    }

    private javax.swing.JButton exit;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel playersLabel;
    private javax.swing.JTextArea playersTextArea;
    private javax.swing.JButton start;
    private javax.swing.JButton stopTimer;
    private javax.swing.JLabel title;
}
