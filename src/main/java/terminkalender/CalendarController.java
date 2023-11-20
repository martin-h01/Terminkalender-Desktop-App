package terminkalender;


import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;

import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;

//import java.awt.*;
import java.net.URL;
import java.time.LocalDate;

import java.time.Month;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class CalendarController implements Initializable {

    //private static Logger log = LogManager.getLogger(CalendarController.class);

    @FXML
    private Label CalendarLabel = new Label();

    @FXML
    private FlowPane calendar;

    @FXML
    private ComboBox<String> monthCombo;

    @FXML
    private ComboBox<Integer> yearCombo;

    @FXML
    private HBox Hbox;


    private void monthCombo(){
        // Populate months in the ComboBox
        monthCombo.getItems().addAll(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        );

        // Set default value to the current month
        monthCombo.setValue(ZonedDateTime.now().format(DateTimeFormatter.ofPattern("MMMM")));
    }


    private void yearCombo(){
        // Populate years in the ComboBox (adjust the range as needed)
        int currentYear = LocalDate.now().getYear();
        yearCombo.getItems().addAll(currentYear - 1, currentYear, currentYear + 1, currentYear + 2, currentYear + 3);

        // Set default value to the current year
        yearCombo.setValue(currentYear);
    }
    private void drawCalendar() {
        // Clear existing content in the calendar
        calendar.getChildren().clear();

        //
        double calendarWidth = calendar.getPrefWidth();
        double calendarHeight = calendar.getPrefHeight();
        double strokeWidth = 1;
        double spacingH = calendar.getHgap();
        double spacingV = calendar.getVgap();

        // Get the selected month and year from ComboBoxes
        String selectedMonth = monthCombo.getValue();
        //log.info("selected Month:" + selectedMonth);
        int selectedYear = yearCombo.getValue();
        //log.info("selected Year:" + selectedYear);

        // Create a ZonedDateTime for the selected month and year
        ZonedDateTime selectedDate = ZonedDateTime.of(selectedYear, getMonthNumber(selectedMonth), 1, 0, 0, 0, 0, ZoneId.systemDefault());
        //log.info("selected ZonedDate:" + selectedDate);
        // Get the maximum number of days in the selected month
        int daysInMonth = selectedDate.getMonth().length(selectedDate.toLocalDate().isLeapYear());
        // Get the day of the week for the first day of the month
        int startDayOfWeek = selectedDate.getDayOfWeek().getValue();
        //log.info("startDayofWeek:"+ startDayOfWeek);

        // Create a grid of buttons to represent the calendar days
        for (int i = 1; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                StackPane stackPane = new StackPane();
                Rectangle rectangle = new Rectangle();
                //Style rectangle
                rectangle.setFill(Color.TRANSPARENT);
                rectangle.setStroke(Color.BLACK);
                rectangle.setStrokeWidth(strokeWidth);

                // Calculate the width and height for each rectangle
                double rectangleWidth = (calendarWidth / 7) - strokeWidth - spacingH;
                double rectangleHeight = (calendarHeight / 6) - strokeWidth - spacingV;

                // Set the size of the rectangle
                rectangle.setWidth(rectangleWidth);
                rectangle.setHeight(rectangleHeight);

                // Add the rectangle to the stackPane

                stackPane.getChildren().add(rectangle);

                // Set the position of the stackPane in the grid
                GridPane.setConstraints(stackPane, j, i);

                // Add the stackPane to the calendar
                calendar.getChildren().add(stackPane);
            }

        }
    }



    // Example method for handling day selection
    private void handleDaySelection(String selectedDay) {
        System.out.println("Selected day: " + selectedDay);
        // You can add your logic for handling the selected day here
    }


    // Helper method to get the month number from its name
    private int getMonthNumber(String monthName) {
        return Month.valueOf(monthName.toUpperCase()).getValue();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        monthCombo();
        yearCombo();
        handleDateSelection();
        drawCalendar();
    }

    @FXML
    public void handleDateSelection() {
        // Get the selected month and year from ComboBoxes
        String selectedMonth = monthCombo.getValue();
        int selectedYear = yearCombo.getValue();

        // Create a formatted string to display
        String formattedDate = String.format("%s %d", selectedMonth, selectedYear);
        CalendarLabel.setText(formattedDate);
        drawCalendar();
    }
}


