package monopoly;

import java.awt.Color;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Monopoly {

    public static void main(String[] args) {
        try {
            URL detect = new URL("https://www.google.com");
            URLConnection connection = detect.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.connect();
        } catch (IOException ex) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(
                        null,
                        "Sorry, An Internet Connection Is Required To Start The Game",
                        "Failure",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(0);
            });
            return;
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setBackground(new Color(0, 250, 0));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
