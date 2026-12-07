package monopoly;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class SQLiteDatabaseTest {

    private static final Logger logger = Logger.getLogger(SQLiteDatabaseTest.class.getName());
    private static FileHandler fileHandler;
    private static final String DB_URL = "jdbc:sqlite:Res/JustRollTheDice_DB.db";
    private static SQLiteDatabase db;
    private static Connection con;

    @BeforeClass
    public static void test1_setUp() throws Exception {
        fileHandler = new FileHandler("test.log", true);
        fileHandler.setFormatter(new SimpleFormatter());
        logger.addHandler(fileHandler);
        db = new SQLiteDatabase(DB_URL);
        con = db.getConnection();
        assertNotNull(con);
        logger.log(Level.INFO, "setUp: PASSED");
    }

    @Test
    public void test2_InsertGameRecord() {
        db.insertGameRecord();
        String query = "SELECT COUNT(*) FROM game";
        try (Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
            logger.log(Level.INFO, "testInsertGameRecord: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testInsertGameRecord: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @Test
    public void test3_InsertPlayerRecord() {
        db.insertPlayerRecord("Max", "192.168.1.1");
        String query = "SELECT COUNT(*) FROM player WHERE ip_address = '192.168.1.1'";
        try (Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
            logger.log(Level.INFO, "testInsertPlayerRecord: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testInsertPlayerRecord: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @Test
    public void test4_InsertPlayingRecord() {
        db.insertPlayingRecord("192.168.1.1");
        String query = "SELECT COUNT(*) FROM playing";
        try (PreparedStatement pstmt = con.prepareStatement(query)) {
            ResultSet rs = pstmt.executeQuery();
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
            logger.log(Level.INFO, "testInsertPlayingRecord: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testInsertPlayingRecord: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @Test
    public void test5_InsertRollRecord() {
        db.insertRollRecord("192.168.1.1");
        String query = "SELECT COUNT(*) FROM roll";
        try (PreparedStatement pstmt = con.prepareStatement(query)) {
            ResultSet rs = pstmt.executeQuery();
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
            logger.log(Level.INFO, "testInsertRollRecord: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testInsertRollRecord: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @Test
    public void test6_UpdatePlayerPoints() {
        db.updatePlayerPoints("192.168.1.1", 100);
        String query = "SELECT result FROM player WHERE ip_address = '192.168.1.1'";
        try (Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            assertTrue(rs.next());
            assertEquals(100, rs.getInt("result"));
            logger.log(Level.INFO, "testUpdatePlayerPoints: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testUpdatePlayerPoints: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @Test
    public void test7_UpdateRollingDicesPoints() {
        db.updateRollingDicesPoints(30, 70, "192.168.1.1");
        String query = "SELECT * FROM roll WHERE playing_id = "
                + "(SELECT id FROM playing WHERE player_id = "
                + "(SELECT id FROM player WHERE ip_address = '192.168.1.1'))";
        try (Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            assertTrue(rs.next());
            assertEquals(30, rs.getInt("first_dice"));
            assertEquals(70, rs.getInt("second_dice"));
            logger.log(Level.INFO, "testUpdateRollingDicesPoints: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testUpdateRollingDicesPoints: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @Test
    public void test8_DeletePlayerRecord() {
        db.deletePlayerRecord("192.168.1.1");
        String query = "SELECT * FROM player WHERE ip_address = '192.168.1.1'";
        try (Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            assertFalse(rs.next());
            logger.log(Level.INFO, "testDeletePlayerRecord: PASSED");
        } catch (SQLException ex) {
            logger.log(Level.INFO, "testDeletePlayerRecord: NOT PASSED");
            fail(ex.getMessage());
        }
    }

    @AfterClass
    public static void test9_tearDown() throws Exception {
        db.closeConnection();
        assertTrue(con.isClosed());
        logger.log(Level.INFO, "tearDown: PASSED");
        logger.removeHandler(fileHandler);
        fileHandler.close();
    }
}
