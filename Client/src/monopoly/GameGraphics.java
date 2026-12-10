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

public final class GameGraphics extends javax.swing.JFrame {

    private final List<String> ipAddresses;
    private final Client client;
    private final String myIPAddress;
    private final String nickname;
    private final Map<String, Boolean> playersQueue;
    private final Map<String, Double> playersPoints;
    private final Map<String, String> playersNicknames;
    private final List<String> connectedClients;
    private final Icon eercast;
    private final SoundEffects soundeffects;
    private final URL rollingDiceSoundEffect;
    private final List<ImageIcon> diceFacesList;
    private ImageIcon diceFace1Image;
    private ImageIcon diceFace2Image;
    private ImageIcon diceFace3Image;
    private ImageIcon diceFace4Image;
    private ImageIcon diceFace5Image;
    private ImageIcon diceFace6Image;
    private Timer scanningPlayersTimer;
    private volatile boolean stopGame;
    private volatile boolean connectionAvailable;
    private boolean gameFinished;
    private String winner;
    private final ExecutorService soundExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "GameGraphics-Sound");
        thread.setDaemon(true);
        return thread;
    });

    public GameGraphics(Client client, String nickname) {
        IconFontSwing.register(FontAwesome.getIconFont());
        this.eercast = IconFontSwing.buildIcon(FontAwesome.EERCAST, 12, Color.WHITE);
        this.client = client;
        this.myIPAddress = client.getLocalIPAddress();
        this.nickname = nickname == null ? "" : nickname.trim();
        this.ipAddresses = new ArrayList<>();
        this.playersQueue = new HashMap<>();
        this.playersPoints = new HashMap<>();
        this.playersNicknames = new HashMap<>();
        this.connectedClients = new ArrayList<>();
        this.diceFacesList = new ArrayList<>(6);
        this.soundeffects = new SoundEffects();
        this.connectionAvailable = true;
        this.stopGame = false;
        this.gameFinished = false;
        this.winner = "";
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
        this.go.setEnabled(false);
        this.setPlayersInPanel();
        this.scanForPlayers();
    }

    private URL getResource(String path) {
        URL resource = GameGraphics.class.getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Resource not found: " + path);
        }
        return resource;
    }

    protected void runTimer() {
        if (this.scanningPlayersTimer != null) {
            return;
        }
        this.scanningPlayersTimer = new Timer("Client-Game-Interface-Timer", true);
        this.scanningPlayersTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (!GameGraphics.this.isDisplayable()) {
                        return;
                    }
                    GameGraphics.this.scanForPlayers();
                    GameGraphics.this.updateTurnInterface();
                });
            }
        }, 500L, 1000L);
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

    private void updateTurnInterface() {
        Boolean myTurn = this.playersQueue.get(this.myIPAddress);
        this.go.setEnabled(this.connectionAvailable && !this.stopGame && !this.gameFinished && myTurn != null && myTurn);
    }

    private void goActionPerformed(java.awt.event.ActionEvent evt) {
        if (this.stopGame || !this.connectionAvailable || this.gameFinished) {
            return;
        }
        Boolean myTurn = this.playersQueue.get(this.myIPAddress);
        if (myTurn == null || !myTurn) {
            return;
        }
        this.go.setEnabled(false);
        this.diceRolling();
        this.playersQueue.put(this.myIPAddress, Boolean.FALSE);
        this.playersNicknames.put(this.myIPAddress, this.nickname);
        this.setPlayersInPanel();
        this.sendPlayersQueue();
    }

    private void diceRolling() {
        Random random = new Random();
        int dice1Face = random.nextInt(6);
        int dice2Face = random.nextInt(6);
        this.soeffects();
        this.dice1.setIcon(this.diceFacesList.get(dice1Face));
        this.dice2.setIcon(this.diceFacesList.get(dice2Face));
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
        int totalPoints = firstDiceValues[index] + secondDiceValues[index];
        Double currentPoints = this.playersPoints.get(this.myIPAddress);
        if (currentPoints == null) {
            return;
        }
        this.playersPoints.put(this.myIPAddress, currentPoints + totalPoints);
    }

    private void sendPlayersQueue() {
        if (!this.connectionAvailable || this.gameFinished) {
            return;
        }
        Data data = new Data(this.playersQueue, this.playersPoints, this.playersNicknames, this.stopGame, this.winner);
        try {
            this.client.sendDataToServer(data);
        } catch (IOException ex) {
            this.connectionLost();
        }
    }

    protected void setData(Data receivedData) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> GameGraphics.this.setData(receivedData));
            return;
        }
        if (receivedData == null || this.gameFinished) {
            return;
        }
        this.playersQueue.clear();
        this.playersQueue.putAll(receivedData.getPlayersQueue());
        this.playersPoints.clear();
        this.playersPoints.putAll(receivedData.getPlayersPoints());
        this.playersNicknames.clear();
        this.playersNicknames.putAll(receivedData.getPlayersNicknames());
        this.connectedClients.clear();
        this.connectedClients.addAll(receivedData.getConnectedClients());
        this.playersNicknames.put(this.myIPAddress, this.nickname);
        this.ipAddresses.clear();
        this.ipAddresses.addAll(receivedData.getPlayersQueue().keySet());
        this.stopGame = receivedData.getGameStopFlag();
        this.winner = receivedData.getWinner();
        this.setPlayersInPanel();
        this.updateTurnInterface();
        this.scanForPlayers();
        if (this.stopGame) {
            this.finishGame();
        }
    }

    protected void connectionLost() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(GameGraphics.this::connectionLost);
            return;
        }
        if (!this.connectionAvailable || this.gameFinished) {
            return;
        }
        this.connectionAvailable = false;
        this.go.setEnabled(false);
        this.playersStatusesLabel.setText("Connection to the server was lost.");
        this.stopScanningTimer();
        JOptionPane.showMessageDialog(this, "The connection to the server has been lost.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        this.client.closeConnection();
        System.exit(0);
    }

    private void finishGame() {
        if (this.gameFinished) {
            return;
        }
        this.gameFinished = true;
        this.stopScanningTimer();
        this.go.setEnabled(false);
        String winnerName = this.playersNicknames.get(this.winner);
        if (winnerName == null || winnerName.trim().isEmpty()) {
            winnerName = this.winner;
        }
        JOptionPane.showMessageDialog(this, "Player " + winnerName + " Won The Game", "Game Over", JOptionPane.INFORMATION_MESSAGE);
        this.client.closeConnection();
        System.exit(0);
    }

    private void scanForPlayers() {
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
            status.append(playerName);
            if (ipAddress.equals(this.myIPAddress)) {
                status.append(" Connected");
            } else if (ipAddress.equals(this.client.getServerIPAddress())) {
                status.append(" Server Connected");
            } else if (this.connectedClients.contains(ipAddress)) {
                status.append(" Connected");
            } else {
                status.append(" Not Connected");
            }
            status.append("     ");
            if ((i + 1) % 4 == 0) {
                status.append("\n");
            }
        }
        this.playersStatusesLabel.setText(status.toString());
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

    protected void sendRegistration() {
        if (!this.connectionAvailable || this.gameFinished) {
            return;
        }
        Map<String, String> registrationNicknames = new HashMap<>();
        registrationNicknames.put(this.myIPAddress, this.nickname);
        Data registrationData = new Data(
                new HashMap<>(),
                new HashMap<>(),
                registrationNicknames,
                false,
                ""
        );
        try {
            this.client.sendDataToServer(registrationData);
        } catch (IOException ex) {
            this.connectionLost();
        }
    }

    @Override
    public void dispose() {
        this.stopScanningTimer();
        this.soundExecutor.shutdownNow();
        if (this.soundeffects.clip != null) {
            this.soundeffects.clip.stop();
            this.soundeffects.clip.close();
            this.soundeffects.clip = null;
        }
        this.client.closeConnection();
        super.dispose();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        this.playersStatusesLabel = new javax.swing.JLabel();
        this.go = new javax.swing.JButton();
        this.jPanel = new javax.swing.JPanel();
        this.dice2 = new javax.swing.JLabel();
        this.dice1 = new javax.swing.JLabel();
        this.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        this.setTitle("Just Roll The Dice");
        this.setResizable(false);
        this.playersStatusesLabel.setBackground(new java.awt.Color(0, 0, 0));
        this.playersStatusesLabel.setFont(new java.awt.Font("Times New Roman", 0, 14));
        this.playersStatusesLabel.setForeground(new java.awt.Color(255, 255, 255));
        this.playersStatusesLabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        this.playersStatusesLabel.setToolTipText("");
        this.playersStatusesLabel.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        this.playersStatusesLabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 0, 0), 3, true));
        this.playersStatusesLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        this.playersStatusesLabel.setOpaque(true);
        this.go.setBackground(new java.awt.Color(205, 255, 220));
        this.go.setFont(new java.awt.Font("Times New Roman", 0, 24));
        this.go.setForeground(new java.awt.Color(255, 0, 0));
        this.go.setText("Go");
        this.go.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        this.go.setCursor(new java.awt.Cursor(java.awt.Cursor.CROSSHAIR_CURSOR));
        this.go.addActionListener(this::goActionPerformed);
        this.jPanel.setBackground(new java.awt.Color(230, 150, 100));
        this.jPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        this.jPanel.setFont(new java.awt.Font("Times New Roman", 0, 11));
        javax.swing.GroupLayout jPanelLayout = new javax.swing.GroupLayout(this.jPanel);
        this.jPanel.setLayout(jPanelLayout);
        jPanelLayout.setHorizontalGroup(jPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGap(0, 228, Short.MAX_VALUE));
        jPanelLayout.setVerticalGroup(jPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGap(0, 190, Short.MAX_VALUE));
        this.dice2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        this.dice1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        this.dice1.setOpaque(true);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this.getContentPane());
        this.getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(this.playersStatusesLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(this.go, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup().addContainerGap(232, Short.MAX_VALUE).addGroup(
                                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup().addComponent(this.jPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(232, 232, 232))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup().addComponent(this.dice2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18).addComponent(this.dice1, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(116, 116, 116))
                        ))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                        .addComponent(this.playersStatusesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 132, Short.MAX_VALUE)
                        .addComponent(this.jPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(this.dice2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(this.dice1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addComponent(this.go, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        this.pack();
        this.setLocationRelativeTo(null);
    }
    private javax.swing.JLabel dice1;
    private javax.swing.JLabel dice2;
    private javax.swing.JButton go;
    private javax.swing.JPanel jPanel;
    protected javax.swing.JLabel playersStatusesLabel;
}
