package Backend;

import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DbCommunicationTest extends ApplicationTest {
    private static final String DB_NAME = "your_db_name";
    private static final String DB_USER = "your_db_user";
    private static final String DB_PASS = "your_db_password";
    private static final String DB_HOST = "81.169.186.129";
    private static final int DB_PORT = 5432;

    @Test
    public void testDatabaseConnection() {
        Connection conn = null;
        try {
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection("jdbc:postgresql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME, DB_USER, DB_PASS);
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        } catch (ClassNotFoundException | SQLException e) {
            fail("Verbindung zur Datenbank konnte nicht hergestellt werden: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }



}