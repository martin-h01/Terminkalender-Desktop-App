package Controller;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import terminkalender.CalendarActivity;

import java.io.*;
import java.net.URL;
import java.time.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class CalendarController implements Initializable {

    private static Logger log = LogManager.getLogger(CalendarController.class);

    ZonedDateTime dateFocus;
    ZonedDateTime today = ZonedDateTime.now();

    Map<Integer, List<CalendarActivity>> activitiesMap = new HashMap<>();


    @FXML
    private Label CalendarLabel = new Label();

    @FXML
    private GridPane calendar;


    @FXML
    private ComboBox<String> monthCombo;

    @FXML
    private ComboBox<Integer> yearCombo;

    @FXML
    private HBox Hbox;


    private void monthCombo() {
        List<String> monthNames = Arrays.stream(Month.values()).map(Month::toString).collect(Collectors.toList());
        monthCombo.getItems().addAll(monthNames);
        log.info("Populated months in the ComboBox: " + monthNames);
        monthCombo.setValue(ZonedDateTime.now().format(DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)));
        log.info("Set default month value");
    }


    private void yearCombo() {
        int currentYear = LocalDate.now().getYear();
        yearCombo.getItems().addAll(currentYear - 1, currentYear, currentYear + 1, currentYear + 2, currentYear + 3);
        yearCombo.setValue(currentYear);
        log.info("Set default year value");
    }


    private void drawCalendar() {
        // Clear existing content in the calendar
        calendar.getChildren().clear();
        log.info("cleared calendar");
        //Calendar Constraints
        double calendarWidth = calendar.getPrefWidth();
        double calendarHeight = calendar.getPrefHeight();
        double strokeWidth = 1 ;
        double spacingH = calendar.getHgap();
        double spacingV = calendar.getVgap();


        // List of activities for a given month
        List<CalendarActivity> calendarActivities = getCalendarActivitiesMonth(dateFocus);
        log.info("Calendar Activities for " + dateFocus.getMonth());
        log.info(calendarActivities);

        // Get the maximum number of days in the selected month
        int monthMaxDate = dateFocus.getMonth().length(dateFocus.toLocalDate().isLeapYear());
        log.info("daysInMonth:" + monthMaxDate);

        // Get the day of the week for the first day of the month
        int startDayOfWeek = dateFocus.getDayOfWeek().getValue();
        log.info("startDayOfWeek:" + startDayOfWeek);


        int dateOffset = ZonedDateTime.of(dateFocus.getYear(), dateFocus.getMonthValue(), 1, 0, 0, 0, 0, dateFocus.getZone()).getDayOfWeek().getValue();


        // Create a grid to represent the calendar days
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                StackPane stackPane = new StackPane();


                Rectangle rectangle = new Rectangle();
                rectangle.setFill(Color.TRANSPARENT);
                rectangle.setStroke(Color.BLACK);
                rectangle.setStrokeWidth(strokeWidth);
                double rectangleWidth =(calendarWidth/7) - strokeWidth - spacingH;
                rectangle.setWidth(rectangleWidth);
                double rectangleHeight = (calendarHeight/6) - strokeWidth - spacingV;
                rectangle.setHeight(rectangleHeight);

                stackPane.getChildren().add(rectangle);



                GridPane.setConstraints(stackPane, j, i);


                int calculatedDate = (j + 1) + (7 * i);
                if (calculatedDate > dateOffset) {
                    int currentDate = calculatedDate - dateOffset;
                    if (currentDate <= monthMaxDate) {
                        Text date = new Text(String.valueOf(currentDate));
                        double textTranslationY = -(rectangleHeight / 2) * 0.75;
                        date.setTranslateY(textTranslationY);
                        stackPane.getChildren().add(date);

                        // Use the calendarActivities directly
                        List<CalendarActivity> activitiesForDate = calendarActivities.stream().filter(activity -> activity.getDate().getDayOfMonth() == currentDate).collect(Collectors.toList());

                        if (!activitiesForDate.isEmpty()) {
                            createCalendarActivity(activitiesForDate, rectangleHeight, rectangleWidth, stackPane);
                        }
                    }
                    if (today.getYear() == dateFocus.getYear() && today.getMonth() == dateFocus.getMonth() && today.getDayOfMonth() == currentDate) {
                        rectangle.setStrokeWidth(strokeWidth + 0.5);
                        rectangle.setStroke(Color.RED);
                    }

                }

                // Add the stackPane to the calendar
                calendar.getChildren().add(stackPane);
            }

        }
    }

    private Map<Integer, List<CalendarActivity>> loadActivitiesFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("src/main/java/terminkalender/activities.dat"))) {

            log.info("Loaded activities from file");
            return (Map<Integer, List<CalendarActivity>>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            log.error("Error loading activities from file", e);
            return new HashMap<>();
        }
    }


    private void saveActivitiesToFile(Map<Integer, List<CalendarActivity>> calendarActivityMap) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("src/main/java/terminkalender/activities.dat"))) {
            log.info("Saved activities to file");
            oos.writeObject(calendarActivityMap);
        } catch (IOException e) {
            log.error("Error saving activities to file", e);
        }
    }

    private Map<Integer, List<CalendarActivity>> createCalendarMap(List<CalendarActivity> calendarActivities) {
        Map<Integer, List<CalendarActivity>> calendarActivityMap = new HashMap<>();
        for (CalendarActivity activity : calendarActivities) {
            int activityDate = activity.getDate().getDayOfMonth();
            calendarActivityMap.computeIfAbsent(activityDate, k -> new ArrayList<>()).add(activity);
        }
        log.info("Created calendar map");
        return calendarActivityMap;
    }


    private void createCalendarActivity(List<CalendarActivity> calendarActivities, double rectangleHeight, double rectangleWidth, StackPane stackPane) {
        VBox calendarActivityBox = new VBox();
        int maxActivitiesToShow = 2;
        int activitiesToShow = Math.min(maxActivitiesToShow, calendarActivities.size());

        for (int k = 0; k < activitiesToShow; k++) {
            Text text = new Text(calendarActivities.get(k).getName() + ", " + calendarActivities.get(k).getDate().toLocalTime());
            calendarActivityBox.getChildren().add(text);

            text.setOnMouseClicked(mouseEvent -> {
                // On Text clicked
                log.info("Clicked on text: " + text.getText());
            });
        }

        if (calendarActivities.size() > maxActivitiesToShow) {
            Text moreActivities = new Text("...");
            calendarActivityBox.getChildren().add(moreActivities);

        }

        calendarActivityBox.setTranslateY((rectangleHeight / 2) * 0.20);
        calendarActivityBox.setMaxWidth(rectangleWidth * 0.8);
        calendarActivityBox.setMaxHeight(rectangleHeight * 0.65);
        calendarActivityBox.setStyle("-fx-background-color:GRAY");

        stackPane.setOnMouseClicked(mouseEvent -> showAllActivitiesDialog(calendarActivities));
        log.info("Clicked on text activity window");
        stackPane.getChildren().add(calendarActivityBox);
    }


    private void showAllActivitiesDialog(List<CalendarActivity> calendarActivities) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("All Activities for the Day");
        dialog.setHeaderText("All activities for the selected day:");

        VBox content = new VBox();
        content.setSpacing(10);

        List<CheckBox> checkBoxes = new ArrayList<>();

        for (CalendarActivity activity : calendarActivities) {
            CheckBox checkBox = new CheckBox(activity.getName() + ", " + activity.getDate().toLocalTime());
            checkBoxes.add(checkBox);
            content.getChildren().add(checkBox);
        }

        ButtonType deleteButton = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(deleteButton, closeButton);

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == deleteButton) {
                // Handle Delete button click
                handleDeleteActivities(checkBoxes, calendarActivities);
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void handleDeleteActivities(List<CheckBox> checkBoxes, List<CalendarActivity> calendarActivities) {
        Iterator<CheckBox> checkBoxIterator = checkBoxes.iterator();
        Iterator<CalendarActivity> activityIterator = calendarActivities.iterator();

        while (checkBoxIterator.hasNext() && activityIterator.hasNext()) {
            CheckBox checkBox = checkBoxIterator.next();
            CalendarActivity activity = activityIterator.next();

            if (checkBox.isSelected()) {
                // Remove the activity if the checkbox is selected
                removeActivityFromMap(activity);
            }
        }

        // Redraw the calendar after removing activities
        drawCalendar();
    }

    private void removeActivityFromMap(CalendarActivity activity) {
        int month = activity.getDate().getMonthValue();
        List<CalendarActivity> activitiesForDay = activitiesMap.get(month);

        if (activitiesForDay != null) {
            activitiesForDay.remove(activity);

            // Save activities map to file after removing an activity
            saveActivitiesToFile(activitiesMap);

            // Update the activitiesMap with the modified list
            activitiesMap.put(month, activitiesForDay);
            log.info(activitiesMap.toString());
        }
    }


    /**
     * @param dateFocus current Date selected
     * @return list with activities from the selected date
     */
    private List<CalendarActivity> getCalendarActivitiesMonth(ZonedDateTime dateFocus) {
        int selectedMonth = dateFocus.getMonthValue();


        return activitiesMap.getOrDefault(selectedMonth, new ArrayList<>());
    }


    // Helper method to get the month number from its name
    private int getMonthNumber(String monthName) {
        // Convert the month name to uppercase
        String uppercaseMonthName = monthName.toUpperCase();

        // Use the uppercase month name to get the Month enum
        return Month.valueOf(uppercaseMonthName).getValue();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Load activities map from file during initialization
        activitiesMap = loadActivitiesFromFile();
        monthCombo();
        yearCombo();
        handleDateSelection();
        System.out.println("Current Working Directory: " + System.getProperty("user.dir"));


        // Perform any necessary operations with the loaded activities map
    }

    @FXML
    public void handleDateSelection() {
        // Get the selected month and year from ComboBoxes
        String selectedMonth = monthCombo.getValue();
        int selectedYear = yearCombo.getValue();

        // Use the correct order for month, day, and year
        dateFocus = ZonedDateTime.of(selectedYear, getMonthNumber(selectedMonth), 1, 0, 0, 0, 0, ZoneId.systemDefault());
        log.info("dateFocus:" + dateFocus);

        // Create a formatted string to display
        String formattedDate = String.format("%s %d", selectedMonth, selectedYear);
        CalendarLabel.setText(formattedDate);

        // Pass the appropriate calendarActivityMap to drawCalendar
        drawCalendar();
    }




    @FXML
    public void addCalendarActivity(ActionEvent actionEvent) {
        // Open dialog screen to input data for the Activity
        Dialog<CalendarActivity> dialog = new Dialog<>();
        dialog.setTitle("Enter Activity");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField textField = new TextField();
        textField.setPromptText("Enter Activity");
        DatePicker datePicker = new DatePicker(dateFocus.toLocalDate());

        // Comboboxes to pick a time
        ComboBox<Integer> hourCombo = new ComboBox<>();
        ComboBox<Integer> minuteCombo = new ComboBox<>();

        // Populate Comboboxes for Time
        for (int i = 0; i < 24; i++) {
            hourCombo.getItems().add(i);
        }
        for (int i = 0; i < 60; i++) {
            minuteCombo.getItems().add(i);
        }
        // Set value to current Time
        hourCombo.setValue(LocalTime.now().getHour());
        minuteCombo.setValue(LocalTime.now().getMinute());

        // Add content to dialogPane
        VBox content = new VBox(8, textField, datePicker);

        // Place hour and minute combo boxes in the same line
        HBox timeBox = new HBox(4, hourCombo, new Label(":"), minuteCombo);
        content.getChildren().add(timeBox);

        dialogPane.setContent(content);

        // Set up custom button handling
        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String activityName = textField.getText().trim();
            if (activityName.isEmpty()) {
                // Show an alert or message indicating that the activity name cannot be empty
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Warning");
                alert.setHeaderText(null);
                alert.setContentText("Activity name cannot be empty!");
                alert.showAndWait();
                event.consume(); // Consume the event to prevent the dialog from closing
            } else {
                // Proceed with handling the OK button click
                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.of(hourCombo.getValue(), minuteCombo.getValue());

                LocalDateTime localDateTime = LocalDateTime.of(date, time);
                ZonedDateTime dateTime = ZonedDateTime.of(localDateTime, ZoneId.systemDefault());

                CalendarActivity activity = new CalendarActivity(dateTime, activityName);

                // Add the activity to the map
                addActivityToMap(activity);

                log.info("Added activity: " + activity);

                log.info(activity);
            }
        });

        Optional<CalendarActivity> optionalCalendarActivity = dialog.showAndWait();
        optionalCalendarActivity.ifPresent((CalendarActivity activity) -> {
            log.info("optional= " + activity.toString());
        });
    }




    private void addActivityToMap(CalendarActivity activity) {
        int month = activity.getDate().getMonthValue();

        List<CalendarActivity> activitiesForDay = activitiesMap.computeIfAbsent(month, k -> new ArrayList<>());

        // Add the new activity to the list
        activitiesForDay.add(activity);

        // Save activities map to file after adding a new activity
        saveActivitiesToFile(activitiesMap);

        // Update the activitiesMap with the modified list
        activitiesMap.put(month, activitiesForDay);
        log.info(activitiesMap.toString());

        // Pass the appropriate calendarActivityMap to drawCalendar
        drawCalendar();
    }


}



