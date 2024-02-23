package Interface;

import javafx.scene.input.MouseEvent;
public interface NavigationController {

    void openCalendar(MouseEvent mouseEvent);
    void openChat(MouseEvent mouseEvent);
    void openNote(MouseEvent mouseEvent);
    void closeApp(MouseEvent mouseEvent);
    void minimizeApp(MouseEvent mouseEvent);
    void borderpane_dragged(MouseEvent mouseEvent);
    void borderpane_pressed(MouseEvent mouseEvent);
}
