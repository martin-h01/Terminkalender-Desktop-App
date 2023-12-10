package terminkalender;

import javafx.scene.layout.BorderPane;
import terminkalender.PrimaryController;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.util.Objects;

public class SceneSwitch {
    public SceneSwitch(BorderPane currentAnchorPane, String fxml) throws IOException{
        BorderPane nextAnchorPane = FXMLLoader.load(Objects.requireNonNull(start_application.class.getResource(fxml)));
        currentAnchorPane.getChildren().removeAll();
        currentAnchorPane.getChildren().setAll(nextAnchorPane);
    }
}
