package monopoly;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import static javax.swing.SwingUtilities.invokeLater;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/**
 *
 * @author muhab
 */
public class MainFrame extends javax.swing.JFrame implements PlayersScanning {

    private final List<String> ipAddresses;
    private String hostIPAddress, nickname;
    private Timer scanningPlayersTimer = null;
    private InetAddress serverIPAddress;
    private volatile Server server;
    private TimerTask scanningPlayersTask = null;
    private final File dbPath = new File("Res/JustRollTheDice_DB.db");
    private final String url = "jdbc:sqlite:" + dbPath.getAbsolutePath();
    private final SQLiteDatabase db;
    private boolean isTimerRunning = false;

    public MainFrame() {
        this.ipAddresses = new ArrayList<>();
        this.initComponents();
        this.setIconImage(new ImageIcon(new File("Images/icon.png").getAbsolutePath()).getImage());
        this.db = new SQLiteDatabase(this.url);
        this.scanForPlayersConnected();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        title = new javax.swing.JLabel();
        start = new javax.swing.JButton();
        exit = new javax.swing.JButton();
        playersLabel = new javax.swing.JLabel();
        stopTimer = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        playersTextArea = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Just Roll The Dice");
        setBackground(new java.awt.Color(0, 250, 0));
        setLocationByPlatform(true);
        setResizable(false);

        title.setBackground(new java.awt.Color(250, 0, 0));
        title.setFont(new java.awt.Font("Times New Roman", 0, 36)); // NOI18N
        title.setForeground(new java.awt.Color(255, 255, 255));
        title.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        title.setText("Just Roll The Dice");
        title.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 2));
        title.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        title.setOpaque(true);

        start.setBackground(new java.awt.Color(0, 0, 0));
        start.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        start.setForeground(new java.awt.Color(255, 255, 255));
        start.setText("Start");
        start.setActionCommand("Start");
        start.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        start.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        start.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                startMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                startMouseExited(evt);
            }
        });
        start.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                startActionPerformed(evt);
            }
        });

        exit.setBackground(new java.awt.Color(0, 0, 0));
        exit.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        exit.setForeground(new java.awt.Color(255, 255, 255));
        exit.setText("Exit");
        exit.setActionCommand("Exit");
        exit.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        exit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                exitMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                exitMouseExited(evt);
            }
        });
        exit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitActionPerformed(evt);
            }
        });

        playersLabel.setBackground(new java.awt.Color(0, 0, 0));
        playersLabel.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        playersLabel.setForeground(new java.awt.Color(255, 255, 255));
        playersLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        playersLabel.setText("Players");
        playersLabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        playersLabel.setOpaque(true);
        playersLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                playersLabelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                playersLabelMouseExited(evt);
            }
        });

        stopTimer.setBackground(new java.awt.Color(0, 0, 0));
        stopTimer.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        stopTimer.setForeground(new java.awt.Color(255, 255, 255));
        stopTimer.setText("Stop Scanning");
        stopTimer.setActionCommand("Stop scanning");
        stopTimer.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));
        stopTimer.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                stopTimerMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                stopTimerMouseExited(evt);
            }
        });
        stopTimer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                stopTimerActionPerformed(evt);
            }
        });

        playersTextArea.setBackground(new java.awt.Color(0, 0, 0));
        playersTextArea.setColumns(20);
        playersTextArea.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        playersTextArea.setForeground(new java.awt.Color(255, 255, 255));
        playersTextArea.setRows(5);
        playersTextArea.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 0, 0), 3, true));
        jScrollPane2.setViewportView(playersTextArea);
        playersTextArea.getAccessibleContext().setAccessibleName("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(114, 114, 114)
                        .addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 134, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(189, 189, 189)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(exit, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(start, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(playersLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(stopTimer, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(title, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(start, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(62, 62, 62)
                        .addComponent(exit, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(playersLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(19, 19, 19)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(19, 19, 19)
                .addComponent(stopTimer, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void startActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_startActionPerformed
        if (this.ipAddresses.size() >= 2) {
            this.nickname = JOptionPane.showInputDialog("Enter your player's nickname");
            try {
                this.stopTimer();
                this.startServerThreadInBackground(this.serverIPAddress, this.hostIPAddress);
                this.setVisible(false);
                this.dispose();
            } catch (Exception ex) {
                System.out.println(ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "At least two players must be connected to start the game. Wait for others", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_startActionPerformed

    private void startServerThreadInBackground(InetAddress serverIPAddress, String hostIPAddress) {
        SwingWorker swingworker = new SwingWorker<Server, Server>() {
            @Override
            protected Server doInBackground() throws Exception {
                Server server = new Server(serverIPAddress, MainFrame.this.ipAddresses);
                return server;
            }

            @Override
            protected void done() {
                try {
                    MainFrame.this.server = get();
                    GameGraphics game = displayTheGame(hostIPAddress, MainFrame.this.server,
                            MainFrame.this.ipAddresses, MainFrame.this.db, MainFrame.this.nickname);
                    game.runTimer();
                    invokeLater(() -> {
                        game.setVisible(true);
                    });
                    MainFrame.this.server.runServerSocket(game);
                } catch (InterruptedException | ExecutionException ex) {
                    Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
                    System.out.println(ex.getMessage());
                }
            }
        };
        swingworker.execute();
    }

    private GameGraphics displayTheGame(String hostIPAddress, Server server,
            List<String> ipAddresses, SQLiteDatabase db, String name) {
        GameGraphics game = new GameGraphics(hostIPAddress, server, ipAddresses, db, name);
        game.setServer(server);
        return game;
    }

    private void exitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitActionPerformed
        System.exit(0);
    }//GEN-LAST:event_exitActionPerformed

    private void stopTimerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stopTimerActionPerformed
        this.stopTimer.setBackground(Color.RED);
        this.stopTimer.setEnabled(false);
        this.stopTimer();
    }//GEN-LAST:event_stopTimerActionPerformed

    private void startMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_startMouseEntered
        this.start.setBackground(Color.RED);
    }//GEN-LAST:event_startMouseEntered

    private void startMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_startMouseExited
        this.start.setBackground(Color.BLACK);
    }//GEN-LAST:event_startMouseExited

    private void exitMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_exitMouseEntered
        this.exit.setBackground(Color.RED);
    }//GEN-LAST:event_exitMouseEntered

    private void exitMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_exitMouseExited
        this.exit.setBackground(Color.BLACK);
    }//GEN-LAST:event_exitMouseExited

    private void playersLabelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_playersLabelMouseEntered
        this.playersLabel.setBackground(Color.RED);
    }//GEN-LAST:event_playersLabelMouseEntered

    private void playersLabelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_playersLabelMouseExited
        this.playersLabel.setBackground(Color.BLACK);
    }//GEN-LAST:event_playersLabelMouseExited

    private void stopTimerMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_stopTimerMouseEntered
        this.stopTimer.setBackground(Color.RED);
    }//GEN-LAST:event_stopTimerMouseEntered

    private void stopTimerMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_stopTimerMouseExited
        this.stopTimer.setBackground(Color.BLACK);
    }//GEN-LAST:event_stopTimerMouseExited

    private void scanForPlayersConnected() {
        try {
            this.serverIPAddress = InetAddress.getLocalHost();
            this.hostIPAddress = this.serverIPAddress.getHostAddress();
            this.ipAddresses.add(this.hostIPAddress);
            this.playersTextArea.append(this.hostIPAddress + " (Server)\n\n");
        } catch (UnknownHostException ex) {
            Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        }
        this.scanningPlayersTimer = new Timer();
        this.scanningPlayersTask = this.scanningPlayersTask(this.hostIPAddress.split("[.]")[2]);
        this.scanningPlayersTimer.scheduleAtFixedRate(scanningPlayersTask, 50L, 50L);
        this.isTimerRunning = true;
    }

    @Override
    public TimerTask scanningPlayersTask(String part) {
        return new TimerTask() {
            @Override
            public void run() {
                MainFrame.this.scanForPlayers(part);
            }
        };
    }

    @Override
    public void scanForPlayers(String part) {
        int timeout = 1000;
        String subnet = "192.168." + part, playerIpAddress;
        for (int i = 0; i < 255; i++) {
            try {
                playerIpAddress = subnet + "." + String.valueOf(i);
                if (InetAddress.getByName(playerIpAddress).isReachable(timeout)
                        && (this.ipAddresses.size() <= 8 && !this.ipAddresses.contains(playerIpAddress)
                        && this.isTimerRunning)) {
                    this.ipAddresses.add(playerIpAddress);
                    if (!playerIpAddress.equals(this.hostIPAddress)) {
                        this.playersTextArea.append(playerIpAddress + "\n\n");
                    }
                }
            } catch (UnknownHostException ex) {
                Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            } catch (IOException ex) {
                Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public List<String> getIpAddressesArrayList() {
        return this.ipAddresses;
    }

    private void stopTimer() {
        this.isTimerRunning = false;
        this.scanningPlayersTask.cancel();
        this.scanningPlayersTimer.cancel();
        this.scanningPlayersTimer.purge();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton exit;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel playersLabel;
    private javax.swing.JTextArea playersTextArea;
    private javax.swing.JButton start;
    private javax.swing.JButton stopTimer;
    private javax.swing.JLabel title;
    // End of variables declaration//GEN-END:variables

    @Override
    public void scanForPlayers() {
    }

    @Override
    public TimerTask scanningPlayersTask() {
        return null;
    }

}
