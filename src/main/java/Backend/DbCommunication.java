package Backend;

import Interface.ChatInterface;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;


public class DbCommunication implements ChatInterface {

    private Connection databaseConnection;
    private Logger log = LogManager.getLogger(DbCommunication.class);

    public DbCommunication(String dbname, String user, String pass) {
        setDatabaseConnection(dbname, user, pass);
    }

    private void setDatabaseConnection(String dbname, String user, String pass) {
        Connection conn = null;
        try {
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection("jdbc:postgresql://81.169.186.129:5432/" + dbname, user, pass);
            if (conn != null) {
                log.info("Verbindung zur Datenbank erfolgreich!");
            } else {
                log.info("Verbindung fehlgeschlagen");
            }

        } catch (Exception e) {
            log.error(e);
        }
        this.databaseConnection = conn;
    }


    public String getTableContent() throws SQLException {
        StringBuilder tableContent = new StringBuilder();

        try {

            // SQL-Query zum Abrufen des Inhalts der Tabelle
            String selectQuery = "SELECT *\n" + "FROM test_chat\n" +
                    "WHERE datum >= NOW() - INTERVAL '24 hours'\n" +
                    "ORDER BY datum DESC;";
            try (Statement stmt = this.databaseConnection.createStatement();
                 ResultSet rs = stmt.executeQuery(selectQuery)) {

                ResultSetMetaData metaData = rs.getMetaData();
                int columns = metaData.getColumnCount();

                // Datenzeilen hinzufügen
                while (rs.next()) {
                    for (int i = 1; i <= columns; i++) {
                        tableContent.append(String.format("%-15s                      ", rs.getString(i)));
                    }
                    tableContent.append("\n\n");

                }
            }
        } catch (Exception e) {
            log.error(e);
        }

        return tableContent.toString();
    }


    public void insertMessage(String message) throws SQLException {
        try {
            // SQL-Query für den Insert
            log.info("Chatnachricht wurde gesendet");
            String insertQuery = "INSERT INTO test_chat (nachricht, datum) VALUES (?, ?)";
            try (PreparedStatement preparedStatement = databaseConnection.prepareStatement(insertQuery)) {
                preparedStatement.setString(1, message);
                preparedStatement.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                preparedStatement.executeUpdate();
            }

            // Nach dem Einfügen einer Nachricht aktualisiere die TextArea direkt
            //updateTextArea(dbname, user, pass);
        } catch (Exception e) {
            log.error(e);
        }


    }





}


