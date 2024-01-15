package Controller;

import Backend.DB_Connection;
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

    public DB_Connection db = new DB_Connection();
    String txt_message;

    @FXML
    private TextField txtfield;
    @FXML
    private TextArea txtArea;



    @FXML
    void sendmessage(MouseEvent event) {

        txt_message = txtfield.getText();
        txtfield.clear();

        // Hier wird die Nachricht an die DB_Connection übergeben
        try {
           // db.insertMessage("martin_db", "martin", "martin#432", txt_message);
            db.insertMessageAndUpdateTextArea("martin_db", "martin", "martin#432", txt_message);

        } catch (SQLException e) {
            e.printStackTrace();
            // Hier kannst du entsprechende Fehlerbehandlung hinzufügen, z.B. eine Fehlermeldung anzeigen
        }

    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        db.conn("martin_db", "martin", "martin#432");
        // Gebe den Inhalt der DB auf der TextArea aus
        try {
            String tableContent = db.getTableContent("martin_db", "martin", "martin#432");
            txtArea.setText(tableContent);
            


        } catch (SQLException e) {
            e.printStackTrace();
            // Hier kannst du entsprechende Fehlerbehandlung hinzufügen, z.B. eine Fehlermeldung anzeigen
        }

        db.setTxtArea(txtArea); // Setze die TextArea im DB_Connection
        updateTextArea(); // Aktualisiere die TextArea zu Beginn

    }

    // Funktion zum Aktualisieren der TextArea mit dem aktuellen Inhalt der Datenbank
    private void updateTextArea() {
        try {
            String tableContent = db.getTableContent("martin_db", "martin", "martin#432");
            txtArea.setText(tableContent);
        } catch (SQLException e) {
            e.printStackTrace();
            // Hier kannst du entsprechende Fehlerbehandlung hinzufügen, z.B. eine Fehlermeldung anzeigen
        }
    }
/*
    Platform.runLater(() -> {
        new Thread(() -> {
            try {
                db.listenForNewMessages();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    });
*/
}