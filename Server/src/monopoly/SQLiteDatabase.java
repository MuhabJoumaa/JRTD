package monopoly;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SQLiteDatabase {

    private static final Logger LOGGER
            = Logger.getLogger(SQLiteDatabase.class.getName());
    private final String url;
    private Connection connection;

    public SQLiteDatabase(String url) {
        this.url = url;
        this.setConnection();
        if (this.connection != null) {
            this.deletePlayerRecord();
        }
    }

    private void setConnection() {
        try {
            this.connection = DriverManager.getConnection(this.url);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Could not connect to database.", ex);
            this.connection = null;
        }
    }

    public synchronized Connection getConnection() {
        return this.connection;
    }

    private boolean isConnectionAvailable() {
        return this.connection != null;
    }

    private synchronized void deletePlayerRecord() {
        String query = "DELETE FROM player;";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void deletePlayerRecord(String ip) {
        String query = "DELETE FROM player WHERE ip_address = ?;";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.setString(1, ip);
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void insertPlayerRecord(
            String nickname,
            String ip) {
        String query
                = "INSERT INTO player(nickname, ip_address) VALUES(?, ?);";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.setString(1, nickname);
            statement.setString(2, ip);
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void insertGameRecord() {
        String query
                = "INSERT INTO game(date_of_game) "
                + "VALUES(datetime('now', 'localtime'));";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void insertPlayingRecord(String ip) {
        String query
                = "INSERT INTO playing(player_id, game_id) "
                + "VALUES((SELECT id FROM player WHERE ip_address = ?), "
                + "(SELECT max(id) FROM game));";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.setString(1, ip);
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void insertRollRecord(String ip) {
        String query
                = "INSERT INTO roll(playing_id) "
                + "VALUES((SELECT id FROM playing "
                + "WHERE player_id = "
                + "(SELECT id FROM player WHERE ip_address = ?)));";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.setString(1, ip);
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void insertPlayerRecord(
            String[] nicknames,
            String[] ipAddresses) {
        if (nicknames == null || ipAddresses == null
                || nicknames.length != ipAddresses.length) {
            throw new IllegalArgumentException(
                    "Nicknames and IP addresses must have equal lengths."
            );
        }
        for (int i = 0; i < nicknames.length; i++) {
            this.insertPlayerRecord(nicknames[i], ipAddresses[i]);
        }
    }

    public synchronized void updatePlayerPoints(
            String ip,
            int result) {
        String query
                = "UPDATE player SET result = ? WHERE ip_address = ?;";
        if (!this.isConnectionAvailable()) {
            return;
        }
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.setInt(1, result);
            statement.setString(2, ip);
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void updateRollingDicesPoints(
            int dice1,
            int dice2,
            String ip) {
        if (!this.isConnectionAvailable()) {
            return;
        }
        this.insertRollRecord(ip);
        String query
                = "UPDATE roll SET first_dice = ?, second_dice = ? "
                + "WHERE playing_id = "
                + "(SELECT id FROM playing WHERE player_id = "
                + "(SELECT id FROM player WHERE ip_address = ?)) "
                + "AND id = (SELECT max(id) FROM roll);";
        try (PreparedStatement statement
                = this.connection.prepareStatement(query)) {
            statement.setInt(1, dice1);
            statement.setInt(2, dice2);
            statement.setString(3, ip);
            statement.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }

    public synchronized void closeConnection() {
        if (this.connection == null) {
            return;
        }
        try {
            if (!this.connection.isClosed()) {
                this.connection.close();
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }
    }
}
