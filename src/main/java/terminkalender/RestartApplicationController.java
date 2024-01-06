package terminkalender;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

import static javafx.application.Application.launch;

public class RestartApplicationController{
    protected Stage stage;
    protected Scene scene;
    @FXML protected ImageView minimizeIcon;
    private Logger log = LogManager.getLogger(RestartApplicationController.class);

    public RestartApplicationController() throws IOException {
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
}
