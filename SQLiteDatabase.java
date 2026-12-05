package monopoly;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SQLiteDatabase {

    private final String url;
    private Connection connection = null;

    public SQLiteDatabase(String url) {
        this.url = url;
        this.setConnection();
        this.deletePlayerRecord();
    }

    private void setConnection() {
        try {
            this.connection = DriverManager.getConnection(this.url);
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        }
    }

    public Connection getConnection() {
        return this.connection;
    }

    private void deletePlayerRecord() {
        String query = "DELETE FROM player;";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public void deletePlayerRecord(String ip) {
        String query = "DELETE FROM player WHERE ip_address = ?;";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.setString(1, ip);
            preparedstatement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public void insertPlayerRecord(String nickname, String ip) {
        String query = "INSERT INTO player(nickname, ip_address) VALUES(?, ?);";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            //System.out.println(nickname);
            preparedstatement.setString(1, nickname);
            preparedstatement.setString(2, ip);
            preparedstatement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public void insertGameRecord() {
        String query = "INSERT INTO game(date_of_game) VALUES(datetime('now', 'localtime'));";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    synchronized public void insertPlayingRecord(String ip) {
        String query = "INSERT INTO playing(player_id, game_id) VALUES((SELECT id FROM player "
                + "WHERE ip_address = ?), (SELECT max(id) FROM game));";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.setString(1, ip);
            preparedstatement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    synchronized public void insertRollRecord(String ip) {
        String query = "INSERT INTO roll(playing_id) VALUES((SELECT id FROM playing "
                + "WHERE player_id = (SELECT id FROM player WHERE ip_address = ?)));";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.setString(1, ip);
            preparedstatement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public void insertPlayerRecord(String[] nicknames, String[] ip_addresses) {
        for (int i = 0; i < nicknames.length; i++) {
            this.insertPlayerRecord(nicknames[i], ip_addresses[i]);
        }
    }

    public void updatePlayerPoints(String ip, int result) {
        String query = "UPDATE player SET result = ? WHERE ip_address = ?;";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.setInt(1, result);
            preparedstatement.setString(2, ip);
            int val = preparedstatement.executeUpdate();
            //System.out.println(val);
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public void updateRollingDicesPoints(int dice1, int dice2, String ip) {
        this.insertRollRecord(ip);
        String query = "UPDATE roll SET first_dice = ?, second_dice = ? WHERE playing_id "
                + "= (SELECT id FROM playing WHERE player_id = (SELECT id FROM player "
                + "WHERE ip_address = ?)) AND id = "
                + "(SELECT max(id) FROM roll);";
        PreparedStatement preparedstatement = null;
        try {
            preparedstatement = this.connection.prepareStatement(query);
            preparedstatement.setInt(1, dice1);
            preparedstatement.setInt(2, dice2);
            preparedstatement.setString(3, ip);
            preparedstatement.executeUpdate();
            //System.out.println(val);
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        } finally {
            try {
                preparedstatement.close();
            } catch (SQLException ex) {
                Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
                System.out.println(ex.getMessage());
            }
        }
    }

    public void closeConnection() {
        try {
            this.connection.close();
        } catch (SQLException ex) {
            Logger.getLogger(SQLiteDatabase.class.getName()).log(Level.SEVERE, null, ex);
            System.out.println(ex.getMessage());
        }
    }
}
