package Backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DB_Connection {

    public Connection conn(String dbname, String user, String pass) {

        Connection conn = null;
        try {
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection("jdbc:postgresql://81.169.186.129:5432/" +dbname,user,pass);
            if (conn != null) {
                System.out.println("Verbindung zur Datenbank erfolglich!");
            } else {
                System.out.println("Verbindung fehlgeschlagen");
            }
            conn.close();



        } catch (Exception e) {
            System.out.println(e);
        }
        return conn;
    }

}
