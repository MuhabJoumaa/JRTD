package monopoly;

import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

public class MainFrame extends javax.swing.JFrame {

    private static final Logger LOGGER = Logger.getLogger(MainFrame.class.getName());
    private static final int MAX_NICKNAME_LENGTH = 30;
    private Client client;
    private String serverIPAddress;
    private String nickname;
    private boolean connecting;

    public MainFrame() {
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
        this.connecting = false;
    }

    private void initComponents() {
        this.title = new javax.swing.JLabel();
        this.start = new javax.swing.JButton();
        this.exit = new javax.swing.JButton();
        this.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        this.setTitle("Just Roll The Dice");
        this.setBackground(new java.awt.Color(0, 250, 0));
        this.setLocationByPlatform(true);
        this.setResizable(false);
        this.title.setBackground(new java.awt.Color(250, 0, 0));
        this.title.setFont(new java.awt.Font("Times New Roman", 0, 36));
        this.title.setForeground(new java.awt.Color(255, 255, 255));
        this.title.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        this.title.setText("Just Roll The Dice");
        this.title.setBorder(
                javax.swing.BorderFactory.createLineBorder(
                        new java.awt.Color(255, 255, 255), 2
                )
        );
        this.title.setCursor(
                new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR)
        );
        this.title.setOpaque(true);
        this.start.setBackground(new java.awt.Color(0, 0, 0));
        this.start.setFont(new java.awt.Font("Times New Roman", 0, 24));
        this.start.setForeground(new java.awt.Color(255, 255, 255));
        this.start.setText("Start");
        this.start.setActionCommand("Start");
        this.start.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 255, 255), 1, true
                )
        );
        this.start.setCursor(
                new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR)
        );
        this.start.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                MainFrame.this.startMouseEntered(evt);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                MainFrame.this.startMouseExited(evt);
            }
        });
        this.start.addActionListener(this::startActionPerformed);
        this.exit.setBackground(new java.awt.Color(0, 0, 0));
        this.exit.setFont(new java.awt.Font("Times New Roman", 0, 24));
        this.exit.setForeground(new java.awt.Color(255, 255, 255));
        this.exit.setText("Exit");
        this.exit.setActionCommand("Exit");
        this.exit.setBorder(
                new javax.swing.border.LineBorder(
                        new java.awt.Color(255, 255, 255), 1, true
                )
        );
        this.exit.setCursor(
                new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR)
        );
        this.exit.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                MainFrame.this.exitMouseEntered(evt);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                MainFrame.this.exitMouseExited(evt);
            }
        });
        this.exit.addActionListener(this::exitActionPerformed);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this.getContentPane());
        this.getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                        .addGap(114, 114, 114)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                                .addComponent(
                                        this.title,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        440,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addComponent(
                                        this.start,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        300,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addComponent(
                                        this.exit,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        300,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                        )
                        .addContainerGap(114, Short.MAX_VALUE)
                )
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addComponent(
                                this.title,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                101,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                        .addGap(55, 55, 55)
                        .addComponent(
                                this.start,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                40,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                        .addGap(62, 62, 62)
                        .addComponent(
                                this.exit,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                40,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                        .addContainerGap(50, Short.MAX_VALUE)
                )
        );
        this.pack();
    }

    private void startActionPerformed(java.awt.event.ActionEvent evt) {
        if (this.connecting) {
            return;
        }
        String enteredIPAddress = JOptionPane.showInputDialog(
                this,
                "Enter the server IP address",
                "Server Connection",
                JOptionPane.QUESTION_MESSAGE
        );
        if (enteredIPAddress == null) {
            return;
        }
        enteredIPAddress = enteredIPAddress.trim();
        if (!this.isValidIPv4(enteredIPAddress)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid IPv4 address.",
                    "Invalid IP Address",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        String enteredNickname = JOptionPane.showInputDialog(
                this,
                "Enter your player's nickname",
                "Player Nickname",
                JOptionPane.QUESTION_MESSAGE
        );
        if (enteredNickname == null) {
            return;
        }
        enteredNickname = enteredNickname.trim();
        if (enteredNickname.isEmpty()
                || enteredNickname.length() > MAX_NICKNAME_LENGTH) {
            JOptionPane.showMessageDialog(
                    this,
                    "The nickname must contain between 1 and "
                    + MAX_NICKNAME_LENGTH + " characters.",
                    "Invalid Nickname",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        this.serverIPAddress = enteredIPAddress;
        this.nickname = enteredNickname;
        this.connectToServerInBackground();
    }

    private boolean isValidIPv4(String ipAddress) {
        String[] parts = ipAddress.split("\\.", -1);
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3) {
                return false;
            }
            for (int j = 0; j < part.length(); j++) {
                if (!Character.isDigit(part.charAt(j))) {
                    return false;
                }
            }
            try {
                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) {
                    return false;
                }
            }catch (NumberFormatException ex) {
                return false;
            }
        }
        return true;
    }

    private void connectToServerInBackground() {
        this.connecting = true;
        this.start.setEnabled(false);
        this.exit.setEnabled(false);
        SwingWorker<Client, Void> worker = new SwingWorker<Client, Void>() {
            @Override
            protected Client doInBackground() throws Exception {
                return new Client(MainFrame.this.serverIPAddress);
            }
            @Override
            protected void done() {
                try {
                    MainFrame.this.client = this.get();
                    GameGraphics game = new GameGraphics(
                            MainFrame.this.client,
                            MainFrame.this.nickname
                    );
                    MainFrame.this.client.runClientSocket(game);
                    game.sendRegistration();
                    game.setVisible(true);
                    game.runTimer();
                    MainFrame.this.setVisible(false);
                    MainFrame.this.dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    MainFrame.LOGGER.log(Level.SEVERE, null, ex);
                    MainFrame.this.handleConnectionError(ex);
                } catch (ExecutionException | RuntimeException ex) {
                    MainFrame.LOGGER.log(Level.SEVERE, null, ex);
                    Throwable cause = ex.getCause();
                    MainFrame.this.handleConnectionError(
                            cause == null ? ex : cause
                    );
                }
            }
        };
        worker.execute();
    }

    private void handleConnectionError(Throwable error) {
        this.connecting = false;
        this.start.setEnabled(true);
        this.exit.setEnabled(true);
        String message = error.getMessage();
        if (message == null || message.trim().isEmpty()) {
            message = error.getClass().getSimpleName();
        }
        JOptionPane.showMessageDialog(
                this,
                "Could not connect to the server:\n" + message,
                "Connection Error",
                JOptionPane.ERROR_MESSAGE
        );
        if (this.client != null) {
            this.client.closeConnection();
            this.client = null;
        }
    }
    
    private void closeApp() {
        if (this.client != null) {
            this.client.closeConnection();
        }
        this.dispose();
        System.exit(0);
    }

    private void exitActionPerformed(java.awt.event.ActionEvent evt) {
        this.closeApp();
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
    
    private javax.swing.JButton exit;
    private javax.swing.JButton start;
    private javax.swing.JLabel title;
}
