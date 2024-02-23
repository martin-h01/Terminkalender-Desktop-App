package Interface;

import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.io.IOException;

public interface NoteControllerInterface {

    void textAreaTyped(KeyEvent event);

    void importFile(MouseEvent mouseEvent) throws IOException;

    void exportFile(MouseEvent mouseEvent) throws IOException;

    void saveFile(MouseEvent event);

}
