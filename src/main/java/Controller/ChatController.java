package Controller;

import Backend.DbCommunication;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class ChatController implements Initializable{

    public DbCommunication dbCommunication;

    String txt_message;

    @FXML
    private TextField txtfield;

    @FXML
    private TextArea txtArea;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // todo marting: try catch mit eigener log message
        this.dbCommunication = new DbCommunication("martin_db", "martin", "martin#432");
        reloadTextArea();

        Task task = new Task<Void>() {
            @Override
            public Void call() throws Exception {
                int i = 0;
                while (true) {
                    final int finalI = i;
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            reloadTextArea();
                        }
                    });
                    i++;
                    Thread.sleep(1000);
                }
            }
        };
        Thread th = new Thread(task);
        th.setDaemon(true);
        th.start();

    }


    @FXML
    void sendmessage(MouseEvent event) {

        txt_message = txtfield.getText();

        // Hier wird die Nachricht an die DB_Connection übergeben
        try {
            dbCommunication.insertMessage(txt_message);
            txtfield.clear();
            reloadTextArea();

        } catch (SQLException e) {
            e.printStackTrace();
            // Hier kannst du entsprechende Fehlerbehandlung hinzufügen, z.B. eine Fehlermeldung anzeigen
        }

    }

    // Funktion zum Aktualisieren der TextArea mit dem aktuellen Inhalt der Datenbank
    private void reloadTextArea() {
        try {
            String tableContent = dbCommunication.getTableContent();
            txtArea.setText(tableContent);
        } catch (SQLException e) {
            e.printStackTrace();
            // Hier kannst du entsprechende Fehlerbehandlung hinzufügen, z.B. eine Fehlermeldung anzeigen
        }
    }
}