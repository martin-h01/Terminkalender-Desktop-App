package Controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.assertions.api.Assertions.assertThat;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationExtension;

import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import terminkalender.CalendarActivity;
import terminkalender.GermanMonth;
import terminkalender.start_application;

import java.security.cert.PolicyNode;
import java.time.*;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;


@ExtendWith(ApplicationExtension.class)
public class CalendarControllerTest extends ApplicationTest {

    private CalendarController controller;

    private Map<Integer, List<CalendarActivity>> activityMap;
    LocalDate localDate = LocalDate.now(); // Set your desired date
    ZonedDateTime dateTime = localDate.atStartOfDay(ZoneId.systemDefault());
    CalendarActivity testActivity = new CalendarActivity(dateTime, "Test Activity");

    @BeforeEach
    public void setUp() throws TimeoutException {
        controller = new CalendarController();
        controller.initialize(null, null);
        activityMap = controller.getActivities();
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
        // Print the scene graph
        System.out.println(robot.lookup(".root").queryAs(Parent.class).getChildrenUnmodifiable());

        List<CalendarActivity> activities = controller.getActivities().get(localDate.getMonthValue());
        AnchorPane anchorPane = lookup("#calendarWindow").query();
        // Ensure that the AnchorPane is found
        assertNotNull(anchorPane);

        // Lookup the button inside the AnchorPane by its ID
        Button activityButton = robot.from(anchorPane).lookup("#ActivityButton").query();

        // Ensure that the button is found
        assertNotNull(activityButton);

        // Now you can interact with the button, for example, click it
        robot.clickOn(activityButton);



        // Locate dialog elements
        TextField activityNameField = robot.lookup("#activityNameField").queryAs(TextField.class);
        ComboBox<Integer> hourCombo = robot.lookup("#hourCombo").queryAs(ComboBox.class);
        ComboBox<Integer> minuteCombo = robot.lookup("#minuteCombo").queryAs(ComboBox.class);
        DatePicker activityDate = robot.lookup("#activityDate").queryAs(DatePicker.class);
        Button okButton = robot.lookup("OK").queryButton();

        // Simulate user input by entering text into the activity name field
        robot.interact(() -> activityNameField.setText("Test Activity"));

        // Set date, hour, and minute
        robot.interact(() -> activityDate.setValue(localDate));
        robot.interact(() -> hourCombo.getSelectionModel().select(10));
        robot.interact(() -> minuteCombo.getSelectionModel().select(30));

        // Simulate user input by clicking the OK button
        robot.interact(() -> okButton.fire());

        // Get the activities after adding the new one
        List<CalendarActivity> addedActivities = controller.loadActivitiesFromFile().get(localDate.getMonthValue());

        // Print out the added activities for debugging
        System.out.println("Added Activities: " + addedActivities);
        System.out.println(activityMap);
        // Create the test activity using the correct constructor




        //Check if one activity has been added
        assertEquals(addedActivities.size(), activities.size() + 1);

    }

    @Test
    public void testRemoveCalendarActivity(FxRobot robot) {
        List<CalendarActivity> activities = activityMap.get(localDate.getMonthValue());
        assertNotNull(activities);
       CalendarActivity addedActivity = activities.get(activities.size() - 1);
       System.out.println(addedActivity.getName());
        System.out.println(testActivity.getName());
        if(addedActivity.getName().equals(testActivity.getName())){
        controller.removeActivityFromMap(addedActivity);
        }

        assertFalse(activities.contains(testActivity));


    }



}

