package terminkalender;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.Objects;

public class start_application extends Application {
//test issue
    public start_application() throws IOException {
    }
    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(start_application.class.getResource("/fxml/mainWindow.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Terminkalender");
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setResizable(false);
        scene.getStylesheets().addAll(
                Objects.requireNonNull(getClass().getResource("/styles/style.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/styles/mode.css")).toExternalForm()
        );

        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) throws IOException {
        launch();

    }
}