package terminkalender;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class start_application extends Application {


    PrimaryController p = new PrimaryController();
    public start_application() throws IOException {
//comment test for issue
    }
    @Override
    public void start(Stage stage) throws IOException {

        //p.sync();
        //p.findcity();

        FXMLLoader fxmlLoader = new FXMLLoader(start_application.class.getResource("/fxml/mainWindow.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Terminkalender");
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setResizable(false);
        scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) throws IOException {
        launch();

    }
}