package terminkalender;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

public class PrimaryController {

    private Logger log = LogManager.getLogger(PrimaryController.class);

    @FXML
    private BorderPane view;

    @FXML
    private ImageView minimizeIcon;

    private double xOffset = 0;
    private double yOffset = 0;

    private Stage stage = new Stage();



    @FXML
    public void viewNote(MouseEvent mouseEvent) {
        log.info("Notizfenster aufgerufen!");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/noteWindow.fxml"));
            Node page2 = loader.load();
            // Setzen geladene Node zur Mitte der BorderPane
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();

        }
    }



    public void viewCalendar(MouseEvent mouseEvent) {

        log.info("Kalenderansicht aufgerufen!");

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/calendarWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();

        }
    }




    @FXML
    void closeApp(MouseEvent event) {

        log.info("Anwendung wurde geschlossen.");
        Platform.exit();

    }



    @FXML
    void minimizeApp(MouseEvent event) {

        Stage stage = (Stage) minimizeIcon.getScene().getWindow();
        stage.setIconified(true);
        log.info("Anwendung wurde minimiert.");

    }



    @FXML
    void openChat(MouseEvent event) {

        log.info("Chat aufgerufen!");

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/chatWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();

        }

    }








}