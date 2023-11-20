package terminkalender;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class PrimaryController {

    @FXML
    private BorderPane view;
    @FXML
    public void viewNote(MouseEvent mouseEvent) {

        try {
            // Laden Sie die page2.fxml-Datei
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/noteWindow.fxml"));
            Node page2 = loader.load();

            // Setzen Sie den eigenen Controller für die page2.fxml, wenn notwendig
            // Page2Controller page2Controller = loader.getController();
            // page2Controller.initialize(); // Rufen Sie eine Initialisierungsmethode auf, wenn vorhanden

            // Setzen Sie die geladene Node zur Mitte der BorderPane
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();
            // Behandeln Sie die IOException entsprechend
        }
    }

    public void openCalendar(MouseEvent mouseEvent) {

        try {
            // Laden Sie die page2.fxml-Datei
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/calendarWindow.fxml"));
            Node page2 = loader.load();

            // Setzen Sie den eigenen Controller für die page2.fxml, wenn notwendig
            // Page2Controller page2Controller = loader.getController();
            // page2Controller.initialize(); // Rufen Sie eine Initialisierungsmethode auf, wenn vorhanden

            // Setzen Sie die geladene Node zur Mitte der BorderPane
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();
            // Behandeln Sie die IOException entsprechend
        }



    }
}