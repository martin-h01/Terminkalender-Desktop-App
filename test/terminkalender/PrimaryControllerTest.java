package terminkalender;

import Controller.NoteController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.util.NodeQueryUtils.hasText;
import static org.testfx.util.NodeQueryUtils.isVisible;

public class PrimaryControllerTest extends ApplicationTest {
    PrimaryController primaryController = new PrimaryController();
    NoteController noteController = new NoteController();
    @Override
    public void start(Stage stage) throws Exception {
        // Lade die Haupt-FXML-Datei und erhalte den Controller
        FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/fxml/mainWindow.fxml"));
        Parent mainRoot = mainLoader.load();
        primaryController = mainLoader.getController();

        // Lade die Notiz-FXML-Datei und erhalte den Controller
        FXMLLoader noteLoader = new FXMLLoader(getClass().getResource("/fxml/noteWindow.fxml"));
        AnchorPane noteRoot = noteLoader.load();
        noteController = noteLoader.getController();

        Scene scene = new Scene(mainRoot);
        stage.setScene(scene);
        stage.show();
    }


    @Test
    public void testCloseApp() {
        // Führe deine closeApp-Methode aus
        clickOn("#closeButton");

        // Überprüfe, ob die Anwendung geschlossen wurde
        assertFalse(Platform.isFxApplicationThread(), "Die Anwendung wurde nicht erfolgreich geschlossen");
    }

    @Test
    public void testNoteWindowOpens() {
        clickOn("#openNoteWindow");

        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#NoteWindow", isVisible());
    }

}

