package Controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.assertions.api.Assertions.assertThat;

import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationExtension;

import org.testfx.framework.junit5.ApplicationTest;
import terminkalender.CalendarActivity;
import terminkalender.GermanMonth;
import terminkalender.start_application;

import java.time.*;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;


@ExtendWith(ApplicationExtension.class)
public class CalendarControllerTest extends ApplicationTest {

    private CalendarController controller;

    @BeforeEach
    public void setUp() throws TimeoutException {
        // Initialize your controller here
        controller = new CalendarController();
        controller.initialize(null, null);
        FxToolkit.registerPrimaryStage();
        FxToolkit.setupApplication(start_application.class);
    }

    @Test
    public void testInitialization() {
        // Test that the controller is not null
        assertNotNull(controller);

        // Test that the label is initialized
        Label calendarLabel = controller.getCalendarLabel();
        assertNotNull(calendarLabel);

        // Test that the calendar grid pane is initialized
        GridPane calendarGrid = controller.getCalendar();
        assertNotNull(calendarGrid);

        // Test that the month combo box is initialized
        ComboBox<GermanMonth> monthCombo = controller.getMonthCombo();
        assertNotNull(monthCombo);

        // Test that the year combo box is initialized
        ComboBox<Integer> yearCombo = controller.getYearCombo();
        assertNotNull(yearCombo);

        // Test that the month combo box has items
        ObservableList<GermanMonth> months = monthCombo.getItems();
        assertNotNull(months);
        assertFalse(months.isEmpty());

        // Test that the year combo box has items
        ObservableList<Integer> years = yearCombo.getItems();
        assertNotNull(years);
        assertFalse(years.isEmpty());
    }

    @Test
    public void testCalendarDefaultDate() {
        // When
        LocalDate currentDate = LocalDate.now();
        int currentYear = currentDate.getYear();

        String germanMonth = String.valueOf(GermanMonth.fromMonthNumber(currentDate.getMonthValue()));
        String expectedText = germanMonth + " " + currentYear;


        // Then
        assertEquals(expectedText, controller.getCalendarLabel().getText());
    }

    @Test
    public void testMonthCombo() {
        ComboBox<GermanMonth> monthCombo = controller.getMonthCombo();
       int monthComboSize = monthCombo.getItems().size();

       assertEquals(12, monthComboSize);
    }

    @Test
    public void testAddCalendarActivity(FxRobot robot) {
        CalendarController controller1 = new CalendarController();

        int activityMapSize = controller1.getActivities().size();
        // Simulate user input by clicking the button to add a new activity
        robot.clickOn("#ActivityButton");

        // Locate dialog elements
        TextField activityNameField = robot.lookup("#activityNameField").queryAs(TextField.class);
        ComboBox<Integer> hourCombo =  robot.lookup("#hourCombo").queryAs(ComboBox.class);
        ComboBox<Integer> minuteCombo =  robot.lookup("#minuteCombo").queryAs(ComboBox.class);
        DatePicker activityDate = robot.lookup("#activityDate").queryAs(DatePicker.class);
        Button okButton = robot.lookup("OK").queryButton();

        // Simulate user input by entering text into the activity name field
        robot.interact(() -> activityNameField.setText("Test Activity"));

        // Set date, hour, and minute
        LocalDate localDate = LocalDate.now(); // Set your desired date
        robot.interact(() -> activityDate.setValue(localDate));
        robot.interact(() -> hourCombo.getSelectionModel().select(10)); // Set your desired hour
        robot.interact(() -> minuteCombo.getSelectionModel().select(30)); // Set your desired minute

        // Simulate user input by clicking the OK button
        robot.interact(() -> okButton.fire());

        // Assert that the dialog has closed and the activity has been added
        Map<Integer, List<CalendarActivity>> activitiesMap = controller1.getActivities();
        assertEquals(activityMapSize + 1, activitiesMap.size()); // Check that the activity map size increased by 1

        // Retrieve the added activity
        List<CalendarActivity> addedActivities = activitiesMap.get(localDate.getMonthValue());
        assertNotNull(addedActivities); // Ensure the list is not null
        assertEquals(1, addedActivities.size()); // Ensure only one activity was added

        CalendarActivity addedActivity = addedActivities.get(0);
        assertEquals("Test Activity", addedActivity.getName()); // Check the name
        assertEquals(localDate, addedActivity.getDate().toLocalDate()); // Check the date
        assertEquals(10, addedActivity.getDate().getHour()); // Check the hour
        assertEquals(30, addedActivity.getDate().getMinute()); // Check the minute
    }


}

