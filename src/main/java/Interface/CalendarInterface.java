package Interface;

import javafx.event.ActionEvent;
import terminkalender.CalendarActivity;

public interface CalendarInterface {

    void handleDateSelection();
    void addCalendarActivity(ActionEvent actionEvent);
    void removeActivityFromMap(CalendarActivity activity);
    void addActivityToMap(CalendarActivity activity);
    void drawCalendar();


}
