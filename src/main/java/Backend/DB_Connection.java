package Backend;

import Controller.ChatController;
import javafx.application.Platform;
import javafx.scene.control.TextArea;

import java.sql.*;


public class DB_Connection {

    private TextArea txtArea;
    public void setTxtArea(TextArea txtArea) {
        this.txtArea = txtArea;
    }


    public Connection conn(String dbname, String user, String pass) {
        Connection conn = null;
        try {
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection("jdbc:postgresql://81.169.186.129:5432/" + dbname, user, pass);
            if (conn != null) {
                System.out.println("Verbindung zur Datenbank erfolgreich!");
            } else {
                System.out.println("Verbindung fehlgeschlagen");
            }


            // ----------------------------------------------------KONSOLEN-AUSGABE-----------------------------------------------
            String querry = "SELECT * FROM test_chat";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(querry);
            int colums = rs.getMetaData().getColumnCount();
            for (int i = 1; i <= colums; i++)
                System.out.print(String.format("%-15s       ", rs.getMetaData().getColumnLabel(i)));

            System.out.println();
            System.out.println("------------------------------------------");

            while (rs.next()) {
                for (int i = 1; i <= colums; i++)
                    System.out.print(String.format("%-15s  ", rs.getString(i)));
                System.out.println();
            }

            rs.close();
            stmt.close();

        } catch (Exception e) {
            System.out.println(e);
        }
        return conn;
    }

    /*

    // Füge diese Methode hinzu, um eine Nachricht in die Tabelle einzufügen
    public void insertMessage(String dbname, String user, String pass, String message) throws SQLException {
        Connection conn = null;
        try {
            conn = conn(dbname, user, pass);

            // SQL-Query für den Insert
            String insertQuery = "INSERT INTO test_chat (nachricht, datum) VALUES (?, ?)";
            try (PreparedStatement preparedStatement = conn.prepareStatement(insertQuery)) {
                preparedStatement.setString(1, message);
                preparedStatement.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                preparedStatement.executeUpdate();
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }
*/
    public String getTableContent(String dbname, String user, String pass) throws SQLException {
        Connection conn = null;
        StringBuilder tableContent = new StringBuilder();

        try {
            conn = conn(dbname, user, pass);

            // SQL-Query zum Abrufen des Inhalts der Tabelle
            String selectQuery = "SELECT * FROM test_chat";
            try (Statement stmt = conn.createStatement();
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
            System.out.println(e);
        } finally {
            if (conn != null) {
                conn.close();
            }
        }

        return tableContent.toString();
    }


    public void insertMessageAndUpdateTextArea(String dbname, String user, String pass, String message) throws SQLException {
        Connection conn = null;
        try {
            conn = conn(dbname, user, pass);

            // SQL-Query für den Insert
            String insertQuery = "INSERT INTO test_chat (nachricht, datum) VALUES (?, ?)";
            try (PreparedStatement preparedStatement = conn.prepareStatement(insertQuery)) {
                preparedStatement.setString(1, message);
                preparedStatement.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                preparedStatement.executeUpdate();
            }

            // Nach dem Einfügen einer Nachricht aktualisiere die TextArea direkt
            updateTextArea(dbname, user, pass);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
        }

    private void updateTextArea(String dbname, String user, String pass) {
        // Aktualisiere die TextArea im JavaFX-Thread
        Platform.runLater(() -> {
            try {
                String tableContent = getTableContent(dbname, user, pass);
                txtArea.setText(tableContent);
            } catch (SQLException e) {
                e.printStackTrace();
                // Hier kannst du entsprechende Fehlerbehandlung hinzufügen, z.B. eine Fehlermeldung anzeigen
            }
        });
    }

    }


