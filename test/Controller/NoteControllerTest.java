package Controller;

import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.Test;

class NoteControllerTest {

    private NoteController noteController;

    @Test
    public void testSaveFileWithContent() {
        // Set up
        noteController = new NoteController();
        noteController.saveButton = new Button();
        noteController.listNotes = new ListView<>();
        noteController.textArea = new TextArea();
        noteController.initialize(null,null);

        String content = "Test content";
        noteController.textArea.setText(content);

        // Test
        noteController.saveFile(null);

        // Verify
        // Assert your expectations here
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