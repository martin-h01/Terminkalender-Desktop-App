package Controller;

import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationExtension;
import terminkalender.start_application;

import java.util.concurrent.TimeoutException;

@ExtendWith(ApplicationExtension.class)
class NoteControllerTest {

    private NoteController noteController;

    @BeforeEach
    public void setUp() throws TimeoutException {
        noteController = new NoteController();
        noteController.initialize(null,null);
        FxToolkit.registerPrimaryStage();
        FxToolkit.setupApplication(start_application.class);

    }



    @Test
    public void testSaveFileWithContent() {

    }

    @Test
    public void testSaveFileWithoutContent() {
        // Set up
        noteController = new NoteController();
        noteController.saveButton = new Button();
        noteController.listNotes = new ListView<>();
        noteController.textArea = new TextArea();
        noteController.initialize(null,null);

        // Test
        noteController.saveFile(null);

        // Verify
        // Assert your expectations here
    }

}