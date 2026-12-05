package monopoly;

import java.awt.Color;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import javax.swing.JOptionPane;
import static javax.swing.SwingUtilities.invokeLater;

public class Monopoly {
    
    static {
        try {
            URL detect = new URL("https://www.google.com");
            URLConnection con = detect.openConnection();
            con.connect();
        } catch (MalformedURLException e) {
            JOptionPane.showMessageDialog(null, "Sorry, An Internet Connection Is Required To Start The Game", "Failure", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Sorry, An Internet Connection Is Required To Start The Game", "Failure", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }
    
    public static void main(String[] args) {
        MainFrame frame = new MainFrame();
        frame.setBackground(new Color(0, 250, 0));
        frame.setLocationRelativeTo(null);
        invokeLater(() -> {
            frame.setVisible(true);
        });
    }
    
}
