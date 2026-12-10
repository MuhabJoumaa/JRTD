package monopoly;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import jiconfont.icons.font_awesome.FontAwesome;

public class GameGraphics extends javax.swing.JFrame implements PlayersScanning {

    private static final int MAX_PLAYERS = 8;
    private static final double INITIAL_POINTS = 1500.0d;
    private static final double WINNING_POINTS = 10000.0d;
    private final List<String> ipAddresses;
    private final String hostIPAddress;
    private final String nickname;
    private final SQLiteDatabase db;
    private Server server;
    private Timer scanningPlayersTimer;
    private final Map<String, Boolean> playersQueue;
    private final Map<String, Double> playersPoints;
    private final Map<String, String> playersNicknames;
    private String winner;
    private boolean stopGame;
    private int playerOrder;
    private int firstDicePoints;
    private int secondDicePoints;
    private final Icon eercast;
    private final SoundEffects soundeffects;
    private final URL rollingDiceSoundEffect;
    private ImageIcon diceFace1Image;
    private ImageIcon diceFace2Image;
    private ImageIcon diceFace3Image;
    private ImageIcon diceFace4Image;
    private ImageIcon diceFace5Image;
    private ImageIcon diceFace6Image;
    private final List<ImageIcon> diceFacesList;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor(),
            soundExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "GameGraphics-Sound");
                thread.setDaemon(true);
                return thread;
            });
    private boolean gameFinished;

    public GameGraphics(String hostIPAddress, Server server, List<String> ipAddresses, SQLiteDatabase db, String nickname) {
        IconFontSwing.register(FontAwesome.getIconFont());
        this.eercast = IconFontSwing.buildIcon(FontAwesome.EERCAST, 12, Color.WHITE);
        this.hostIPAddress = hostIPAddress;
        this.server = server;
        this.db = db;
        this.nickname = nickname == null ? "" : nickname;
        this.ipAddresses = new ArrayList<>(ipAddresses);
        this.playersQueue = new HashMap<>(MAX_PLAYERS);
        this.playersPoints = new HashMap<>(MAX_PLAYERS);
        this.playersNicknames = new HashMap<>(MAX_PLAYERS);
        this.diceFacesList = new ArrayList<>(6);
        this.soundeffects = new SoundEffects();
        this.rollingDiceSoundEffect = this.getResource("/Sounds/RollingDiceSoundEffect.wav");
        this.diceFace1Image = new ImageIcon(this.getResource("/Images/1.jpg"));
        this.diceFace2Image = new ImageIcon(this.getResource("/Images/2.jpg"));
        this.diceFace3Image = new ImageIcon(this.getResource("/Images/3.jpg"));
        this.diceFace4Image = new ImageIcon(this.getResource("/Images/4.jpg"));
        this.diceFace5Image = new ImageIcon(this.getResource("/Images/5.jpg"));
        this.diceFace6Image = new ImageIcon(this.getResource("/Images/6.jpg"));
        this.initComponents();
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evt) {
                GameGraphics.this.dispose();
                System.exit(0);
            }
        });
        this.setIconImage(new ImageIcon(this.getResource("/Images/icon.png")).getImage());
        this.initDicesIcons();
        this.initializePlayers();
        this.setPlayersInPanel();
        this.updateTurnInterface();
        this.db.insertGameRecord();
        this.insertInitialPlayersIntoDatabase();
    }

    private URL getResource(String path) {
        URL resource = GameGraphics.class.getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Resource not found: " + path);
        }
        return resource;
    }

    private void initializePlayers() {
        if (this.ipAddresses.isEmpty()) {
            this.ipAddresses.add(this.hostIPAddress);
        }
        if (!this.ipAddresses.contains(this.hostIPAddress)) {
            this.ipAddresses.add(0, this.hostIPAddress);
        }
        if (this.ipAddresses.size() > MAX_PLAYERS) {
            while (this.ipAddresses.size() > MAX_PLAYERS) {
                this.ipAddresses.remove(this.ipAddresses.size() - 1);
            }
        }
        // this.ipAddresses.remove(this.ipAddresses.size() - 1);
        this.ipAddresses.stream().map((ipAddress) -> {
            this.playersQueue.put(ipAddress, Boolean.FALSE);
            return ipAddress;
        }).map((ipAddress) -> {
            this.playersPoints.put(ipAddress, INITIAL_POINTS);
            return ipAddress;
        }).filter((ipAddress) -> (ipAddress.equals(this.hostIPAddress))).forEachOrdered((ipAddress) -> {
            this.playersNicknames.put(ipAddress, this.nickname);
        });
        this.playerOrder = 0;
        if (!this.ipAddresses.isEmpty()) {
            this.playersQueue.put(this.ipAddresses.get(this.playerOrder), Boolean.TRUE);
        }
    }

    private void insertInitialPlayersIntoDatabase() {
        this.ipAddresses.forEach((ipAddress) -> {
            String playerNickname = this.playersNicknames.get(ipAddress);
            if (playerNickname == null || playerNickname.trim().isEmpty()) {
                playerNickname = ipAddress;
            }
            final String finalNickname = playerNickname;
            final String finalIPAddress = ipAddress;
            this.databaseExecutor.execute(() -> {
                GameGraphics.this.db.insertPlayerRecord(finalNickname, finalIPAddress);
                GameGraphics.this.db.insertPlayingRecord(finalIPAddress);
            });
        });
    }

    protected void runTimer() {
        if (this.scanningPlayersTimer != null) {
            return;
        }
        this.scanningPlayersTimer = new Timer("GameGraphics-PlayersScanner", true);
        this.scanningPlayersTimer.scheduleAtFixedRate(this.scanningPlayersTask(), 500L, 1000L);
    }

    private void setPlayersInPanel() {
        this.jPanel.removeAll();
        int y = 5;
        for (String ipAddress : this.ipAddresses) {
            Double points = this.playersPoints.get(ipAddress);
            if (points == null) {
                continue;
            }
            String playerNickname = this.playersNicknames.get(ipAddress);
            String playerViewer = playerNickname == null || playerNickname.trim().isEmpty() ? ipAddress : playerNickname;
            javax.swing.JLabel playerLabel = new javax.swing.JLabel(playerViewer + ": " + points + "M");
            playerLabel.setFont(new Font("Serif", Font.BOLD, 13));
            playerLabel.setIcon(this.eercast);
            playerLabel.setBounds(10, y, 210, 40);
            this.jPanel.add(playerLabel);
            y += 25;
        }
        this.jPanel.revalidate();
        this.jPanel.repaint();
    }

    private void initDicesIcons() {
        this.diceFace1Image = new ImageIcon(this.diceFace1Image.getImage().getScaledInstance(70, 60, Image.SCALE_SMOOTH));
        this.diceFace2Image = new ImageIcon(this.diceFace2Image.getImage().getScaledInstance(70, 60, Image.SCALE_SMOOTH));
        this.diceFace3Image = new ImageIcon(this.diceFace3Image.getImage().getScaledInstance(70, 60, Image.SCALE_SMOOTH));
        this.diceFace4Image = new ImageIcon(this.diceFace4Image.getImage().getScaledInstance(70, 60, Image.SCALE_SMOOTH));
        this.diceFace5Image = new ImageIcon(this.diceFace5Image.getImage().getScaledInstance(70, 60, Image.SCALE_SMOOTH));
        this.diceFace6Image = new ImageIcon(this.diceFace6Image.getImage().getScaledInstance(70, 60, Image.SCALE_SMOOTH));
        this.diceFacesList.add(this.diceFace1Image);
        this.diceFacesList.add(this.diceFace2Image);
        this.diceFacesList.add(this.diceFace3Image);
        this.diceFacesList.add(this.diceFace4Image);
        this.diceFacesList.add(this.diceFace5Image);
        this.diceFacesList.add(this.diceFace6Image);
        this.dice1.setIcon(this.diceFace1Image);
        this.dice2.setIcon(this.diceFace1Image);
    }

    private void updateTurnInterface() {
        Boolean hostQueue = this.playersQueue.get(this.hostIPAddress);
        this.go.setEnabled(hostQueue != null && hostQueue && !this.stopGame);
    }

    private void advanceTurn() {
        if (this.ipAddresses.isEmpty()) {
            return;
        }
        int totalPlayers = this.ipAddresses.size();
        for (int i = 0; i < totalPlayers; i++) {
            this.playerOrder = (this.playerOrder + 1) % totalPlayers;
            String nextPlayerIP = this.ipAddresses.get(this.playerOrder);
            boolean connected = nextPlayerIP.equals(this.hostIPAddress)
                    || (this.server != null && this.server.isClientConnected(nextPlayerIP));
            if (connected) {
                this.ipAddresses.forEach((ipAddress) -> {
                    this.playersQueue.put(ipAddress, Boolean.FALSE);
                });
                this.playersQueue.put(nextPlayerIP, Boolean.TRUE);
                this.updateTurnInterface();
                return;
            }
        }
        this.ipAddresses.forEach((ipAddress) -> {
            this.playersQueue.put(ipAddress, Boolean.FALSE);
        });
        this.updateTurnInterface();
    }

    private void goActionPerformed(java.awt.event.ActionEvent evt) {
        if (this.stopGame || !this.isHostTurn()) {
            return;
        }
        this.go.setEnabled(false);
        this.diceRolling();
        this.setPlayersInPanel();
        this.checkWinner();
        if (!this.stopGame) {
            this.advanceTurn();
        }
        this.broadcastGameState();
    }

    private boolean isHostTurn() {
        Boolean hostQueue = this.playersQueue.get(this.hostIPAddress);
        return hostQueue != null && hostQueue;
    }

    private void diceRolling() {
        Random random = new Random();
        int dice1Face = random.nextInt(6);
        int dice2Face = random.nextInt(6);
        this.soeffects();
        this.dice1.setIcon(this.diceFacesList.get(dice1Face));
        this.dice2.setIcon(this.diceFacesList.get(dice2Face));
        this.calculateDicePoints(dice1Face, dice2Face);
        int totalPoints = this.firstDicePoints + this.secondDicePoints;
        Double currentPoints = this.playersPoints.get(this.hostIPAddress);
        if (currentPoints == null) {
            return;
        }
        double newPoints = currentPoints + totalPoints;
        this.playersPoints.put(this.hostIPAddress, newPoints);
        this.updatePlayerPointsInDatabase(this.hostIPAddress, (int) newPoints);
        this.updateDicePointsInDatabase(this.hostIPAddress, this.firstDicePoints, this.secondDicePoints);
    }

    private void calculateDicePoints(int dice1Face, int dice2Face) {
        int[] firstDiceValues = {
            25, 35, 50, 70, 150, 170,
            165, 200, 238, 384, 110, 150,
            532, 398, 81, 600, 53, 700,
            800, 500, 486, 970, 150, 500,
            500, 600, 893, 189, 1000, 700,
            1000, 1300, 483, 500, 847, 900
        };
        int[] secondDiceValues = {
            25, 65, 100, 130, 100, 130,
            185, 200, 212, 116, 440, 450,
            118, 302, 669, 200, 797, 200,
            150, 500, 564, 130, 1000, 700,
            750, 700, 457, 1211, 450, 800,
            550, 300, 1167, 1200, 903, 900
        };
        int index = dice1Face * 6 + dice2Face;
        this.firstDicePoints = firstDiceValues[index];
        this.secondDicePoints = secondDiceValues[index];
    }

    protected void broadcastGameState() {
        if (this.server == null) {
            return;
        }
        Data gameData = new Data(
                this.playersQueue,
                this.playersPoints, 
                this.playersNicknames,
                this.stopGame,
                this.winner,
                this.server.getConnectedClients()
        );
        this.server.broadcast(gameData);
    }

    protected void setData(String clientIP, Data receivedData) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> GameGraphics.this.setData(clientIP, receivedData));
            return;
        }
        if (this.stopGame || receivedData == null || !this.ipAddresses.contains(clientIP) || clientIP.equals(this.hostIPAddress)) {
            return;
        }
        String receivedNickname = receivedData.getPlayersNicknames().get(clientIP);
        if (receivedNickname != null && !receivedNickname.trim().isEmpty()) {
            this.playersNicknames.put(clientIP, receivedNickname.trim());
        }
        Double receivedPoints = receivedData.getPlayersPoints().get(clientIP);
        if (receivedPoints == null) {
            this.setPlayersInPanel();
            this.scanForPlayers();
            this.broadcastGameState();
            return;
        }
        Boolean currentTurn = this.playersQueue.get(clientIP);
        if (currentTurn == null || !currentTurn) {
            return;
        }
        Double currentPoints = this.playersPoints.get(clientIP);
        if (currentPoints == null || receivedPoints < currentPoints) {
            return;
        }
        this.playersPoints.put(clientIP, receivedPoints);
        this.updatePlayerPointsInDatabase(clientIP, receivedPoints.intValue());
        this.setPlayersInPanel();
        this.checkWinner();
        if (!this.stopGame) {
            this.advanceTurn();
        }
        this.broadcastGameState();
    }

    protected void setServer(Server server) {
        this.server = server;
    }

    private void checkWinner() {
        if (this.stopGame) {
            return;
        }
        for (String ipAddress : this.ipAddresses) {
            Double points = this.playersPoints.get(ipAddress);
            if (points != null && points >= WINNING_POINTS) {
                this.winner = ipAddress;
                this.stopGame = true;
                this.gameFinished = true;
                this.go.setEnabled(false);
                this.broadcastGameState();
                this.finishGame();
                return;
            }
        }
    }

    private void finishGame() {
        this.stopScanningTimer();
        String winnerName = this.playersNicknames.get(this.winner);
        if (winnerName == null || winnerName.trim().isEmpty()) {
            winnerName = this.winner;
        }
        JOptionPane.showMessageDialog(this, "Player " + winnerName + " Won The Game", "Game Over", JOptionPane.INFORMATION_MESSAGE);
        this.databaseExecutor.shutdown();
        if (this.server != null) {
            this.server.closeServer();
        }
        this.db.closeConnection();
        System.exit(0);
    }

    @Override
    public TimerTask scanningPlayersTask() {
        return new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (GameGraphics.this.stopGame) {
                        return;
                    }
                    GameGraphics.this.scanForPlayers();
                    GameGraphics.this.updateTurnInterface();
                    GameGraphics.this.checkWinner();
                });
            }
        };
    }

    @Override
    public synchronized void scanForPlayers() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::scanForPlayers);
            return;
        }
        StringBuilder status = new StringBuilder();
        for (int i = 0; i < this.ipAddresses.size(); i++) {
            String ipAddress = this.ipAddresses.get(i);
            String playerName = this.playersNicknames.get(ipAddress);
            if (playerName == null || playerName.trim().isEmpty()) {
                playerName = ipAddress;
            }
            boolean connected = ipAddress.equals(this.hostIPAddress)
                    || (this.server != null && this.server.isClientConnected(ipAddress));
            status.append(playerName);
            status.append(connected ? " Connected" : " Not Connected");
            status.append("     ");
            if ((i + 1) % 4 == 0) {
                status.append("\n");
            }
        }
        this.playersStatusesLabel.setText(status.toString());
        if (this.stopGame || this.ipAddresses.isEmpty()) {
            return;
        }
        String currentPlayerIP = this.ipAddresses.get(this.playerOrder);
        boolean currentPlayerConnected = currentPlayerIP.equals(this.hostIPAddress)
                || (this.server != null && this.server.isClientConnected(currentPlayerIP));
        if (!currentPlayerConnected) {
            this.advanceTurn();
            this.broadcastGameState();
        }
    }

    @Override
    public void scanForPlayers(String part) {
    }

    @Override
    public TimerTask scanningPlayersTask(String part) {
        return null;
    }

    private void updatePlayerPointsInDatabase(final String ip, final int points) {
        this.databaseExecutor.execute(() -> GameGraphics.this.db.updatePlayerPoints(ip, points));
    }

    private void updateDicePointsInDatabase(final String ip, final int dice1, final int dice2) {
        this.databaseExecutor.execute(() -> GameGraphics.this.db.updateRollingDicesPoints(dice1, dice2, ip));
    }

    private void soeffects() {
        this.soundExecutor.execute(() -> {
            try {
                if (this.soundeffects.clip != null) {
                    this.soundeffects.clip.stop();
                    this.soundeffects.clip.close();
                }
                this.soundeffects.clip = AudioSystem.getClip();
                try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(this.rollingDiceSoundEffect)) {
                    this.soundeffects.clip.open(audioInputStream);
                }
                this.soundeffects.clip.start();
            } catch (IOException | javax.sound.sampled.LineUnavailableException | javax.sound.sampled.UnsupportedAudioFileException | RuntimeException ex) {
                System.err.println("Could not play dice sound: " + ex.getMessage());
            }
        });
    }

    private void stopScanningTimer() {
        if (this.scanningPlayersTimer != null) {
            this.scanningPlayersTimer.cancel();
            this.scanningPlayersTimer.purge();
            this.scanningPlayersTimer = null;
        }
    }

    @Override
    public void dispose() {
        this.stopScanningTimer();
        this.databaseExecutor.shutdown();
        if (this.server != null) {
            this.server.closeServer();
        }
        this.db.closeConnection();
        this.soundExecutor.shutdownNow();
        if (this.soundeffects.clip != null) {
            this.soundeffects.clip.stop();
            this.soundeffects.clip.close();
            this.soundeffects.clip = null;
        }
        super.dispose();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        playersStatusesLabel = new javax.swing.JLabel();
        go = new javax.swing.JButton();
        jPanel = new javax.swing.JPanel();
        dice2 = new javax.swing.JLabel();
        dice1 = new javax.swing.JLabel();
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Just Roll The Dice");
        setResizable(false);
        playersStatusesLabel.setBackground(new java.awt.Color(0, 0, 0));
        playersStatusesLabel.setFont(new java.awt.Font("Times New Roman", 0, 14));
        playersStatusesLabel.setForeground(new java.awt.Color(255, 255, 255));
        playersStatusesLabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        playersStatusesLabel.setToolTipText("");
        playersStatusesLabel.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        playersStatusesLabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 0, 0), 3, true));
        playersStatusesLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        playersStatusesLabel.setOpaque(true);
        go.setBackground(new java.awt.Color(205, 255, 220));
        go.setFont(new java.awt.Font("Times New Roman", 0, 24));
        go.setForeground(new java.awt.Color(255, 0, 0));
        go.setText("Go");
        go.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        go.setCursor(new java.awt.Cursor(java.awt.Cursor.CROSSHAIR_CURSOR));
        go.addActionListener(this::goActionPerformed);
        jPanel.setBackground(new java.awt.Color(230, 150, 100));
        jPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jPanel.setFont(new java.awt.Font("Times New Roman", 0, 11));
        javax.swing.GroupLayout jPanelLayout = new javax.swing.GroupLayout(jPanel);
        jPanel.setLayout(jPanelLayout);
        jPanelLayout.setHorizontalGroup(jPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGap(0, 228, Short.MAX_VALUE));
        jPanelLayout.setVerticalGroup(jPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGap(0, 190, Short.MAX_VALUE));
        dice2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        dice1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        dice1.setOpaque(true);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(playersStatusesLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(go, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup().addContainerGap(232, Short.MAX_VALUE).addGroup(
                                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup().addComponent(jPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(232, 232, 232))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup().addComponent(dice2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(dice1, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(116, 116, 116))
                        ))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(playersStatusesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 132, Short.MAX_VALUE)
                                .addComponent(jPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(dice2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(dice1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(10, 10, 10)
                                .addComponent(go, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pack();
        setLocationRelativeTo(null);
    }
    private javax.swing.JLabel dice1;
    private javax.swing.JLabel dice2;
    private javax.swing.JButton go;
    private javax.swing.JPanel jPanel;
    protected javax.swing.JLabel playersStatusesLabel;
}
