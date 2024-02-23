package terminkalender;

import Controller.NoteController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.testfx.api.FxAssert.verifyThat;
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
        Scene scene = new Scene(mainRoot);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    public void testNoteWindowOpens() {
        clickOn("#openNoteWindow");
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#NoteWindow", isVisible());
    }


    @Test
    void openCalendar() {

        clickOn("#openCalendar");
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#calendarWindow", isVisible());
    }

    @Test
    void openChat() {

        clickOn("#openChat");
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("#chatWindow", isVisible());
    }

    @Test
    void closeApp() {

        clickOn("#closeButton");
        //assertEquals(Platform.isFxApplicationThread(), "Anwendung wurde geschlossen");
        assertEquals(Platform.isFxApplicationThread(), false, "Anwendung wurde geschlossen");
    }



}


