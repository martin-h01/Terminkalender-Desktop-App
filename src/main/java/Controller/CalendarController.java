package Controller;


import Interface.CalendarInterface;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;

import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import terminkalender.CalendarActivity;
import terminkalender.GermanMonth;

import java.io.*;
import java.net.URL;
import java.time.*;

import java.util.*;
import java.util.stream.Collectors;

public class CalendarController implements Initializable, CalendarInterface {

    private static Logger log = LogManager.getLogger(CalendarController.class);
    ZonedDateTime dateFocus;
    ZonedDateTime today = ZonedDateTime.now();
    Map<Integer, List<CalendarActivity>> activitiesMap = new HashMap<>();


    @FXML
    private Label calendarLabel = new Label();
    @FXML
    private GridPane calendar = new GridPane();
    @FXML
    private ComboBox<GermanMonth> monthCombo = new ComboBox<>();
    @FXML
    private ComboBox<Integer> yearCombo= new ComboBox<>();

    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Load activities map from file during initialization
        activitiesMap = loadActivitiesFromFile();

        initMonthCombo();
        initYearCombo();
        handleDateSelection();
    }

    private void initMonthCombo() {
        monthCombo.getItems().addAll(Arrays.asList(GermanMonth.values()));
        log.info("Populated months in the ComboBox: " + Arrays.asList(GermanMonth.values()));

        // Get the current month from the system
        LocalDate currentSystemDate = LocalDate.now();
        int currentMonthNumber = currentSystemDate.getMonthValue();

        // Find the corresponding GermanMonth enum
        GermanMonth currentGermanMonth = GermanMonth.fromMonthNumber(currentMonthNumber);

        // Set the default value in the ComboBox
        monthCombo.setValue(currentGermanMonth);
    }
    @FXML
    public void handleDateSelection() {
        // Get the selected month and year from ComboBoxes
        GermanMonth selectedMonth = monthCombo.getValue();
        int selectedYear = yearCombo.getValue();

        // Use the correct order for month, day, and year
        dateFocus = ZonedDateTime.of(selectedYear, selectedMonth.getMonthNumber(), 1, 0, 0, 0, 0, ZoneId.systemDefault());
        log.info("dateFocus:" + dateFocus);

        // Create a formatted string to display
        String formattedDate = String.format("%s %d", selectedMonth, selectedYear);
        calendarLabel.setText(formattedDate);

        // Pass the appropriate calendarActivityMap to drawCalendar
        drawCalendar();
    }

    private void initYearCombo() {
        int currentYear = LocalDate.now().getYear();
        yearCombo.getItems().addAll(currentYear - 1, currentYear, currentYear + 1, currentYear + 2, currentYear + 3);
        yearCombo.setValue(currentYear);
        log.info("Set default year value");
    }


    public void drawCalendar() {
        clearExistingContent();

        double calendarWidth = calendar.getPrefWidth();
        double calendarHeight = calendar.getPrefHeight();

        List<CalendarActivity> calendarActivities = getCalendarActivitiesMonth(dateFocus);
        log.info("Calendar Activities for " + dateFocus.getMonth());
        log.info(calendarActivities);

        int monthMaxDate = dateFocus.getMonth().length(dateFocus.toLocalDate().isLeapYear());
        log.info("daysInMonth:" + monthMaxDate);

        int startDayOfWeek = dateFocus.getDayOfWeek().getValue();
        log.info("startDayOfWeek:" + startDayOfWeek);

        int dateOffset = ZonedDateTime.of(dateFocus.getYear(), dateFocus.getMonthValue(), 1, 0, 0, 0, 0, dateFocus.getZone()).getDayOfWeek().getValue();

        createCalendarGrid(calendarWidth, calendarHeight, dateOffset, monthMaxDate, startDayOfWeek, calendarActivities);
    }

    private void clearExistingContent() {
        calendar.getChildren().clear();
        log.info("cleared calendar");
    }

    private void createCalendarGrid(double calendarWidth, double calendarHeight, int dateOffset, int monthMaxDate, int startDayOfWeek, List<CalendarActivity> calendarActivities) {
        // Clear the existing content
        clearExistingContent();

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                StackPane stackPane = createStackPane(calendarWidth, calendarHeight);

                int calculatedDate = (j + 1) + (7 * i);
                if (calculatedDate > dateOffset && calculatedDate - dateOffset <= monthMaxDate) {
                    processValidDate(stackPane, calculatedDate, dateOffset, monthMaxDate, calendarActivities);
                    markToday(stackPane, calculatedDate, dateOffset);
                }

                GridPane.setConstraints(stackPane, j, i); // Set the position in the GridPane
                calendar.getChildren().add(stackPane);
            }
        }
    }

    private StackPane createStackPane(double calendarWidth, double calendarHeight) {
        StackPane stackPane = new StackPane();

        Rectangle rectangle = createRectangle(calendarWidth, calendarHeight);
        stackPane.getChildren().add(rectangle);

        return stackPane;
    }

    private Rectangle createRectangle(double calendarWidth, double calendarHeight) {
        Rectangle rectangle = new Rectangle();
        rectangle.setFill(Color.TRANSPARENT);
        rectangle.setStroke(Color.BLACK);
        rectangle.setStrokeWidth(1);

        double rectangleWidth = (calendarWidth / 7) - 1 - calendar.getHgap();
        rectangle.setWidth(rectangleWidth);
        double rectangleHeight = (calendarHeight / 6) - 1 - calendar.getVgap();
        rectangle.setHeight(rectangleHeight);

        return rectangle;
    }

    private void processValidDate(StackPane stackPane, int calculatedDate, int dateOffset, int monthMaxDate, List<CalendarActivity> calendarActivities) {
        int currentDate = calculatedDate - dateOffset;

        Text date = new Text(String.valueOf(currentDate));

        //Sets date alignment to top left corner
        StackPane.setAlignment(date, Pos.TOP_LEFT);

        double textTranslationY = stackPane.getHeight() * 1;
        double textPadding = 5.0; // Adjust the padding as needed

        date.setTranslateY(textTranslationY + textPadding);
        date.setTranslateX(textPadding);

        stackPane.getChildren().add(date);

        List<CalendarActivity> activitiesForDate = calendarActivities.stream()
                .filter(activity -> activity.getDate().getDayOfMonth() == currentDate)
                .collect(Collectors.toList());

        if (!activitiesForDate.isEmpty()) {
            createCalendarActivity(activitiesForDate, stackPane.getHeight(), stackPane.getWidth(), stackPane);
        }
    }


    private void markToday(StackPane stackPane, int calculatedDate, int dateOffset) {
        int currentDate = calculatedDate - dateOffset;
        if (today.getYear() == dateFocus.getYear() && today.getMonth() == dateFocus.getMonth() && today.getDayOfMonth() == currentDate) {
            Rectangle rectangle = (Rectangle) stackPane.getChildren().get(0);
            rectangle.setStrokeWidth(rectangle.getStrokeWidth() + 0.5);
            rectangle.setStroke(Color.RED);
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
            String activityName = calendarActivities.get(k).getName();
            if (activityName.length() > 9) {
                // Limit the displayed length to 9 characters and append "..."
                activityName = activityName.substring(0, 6) + "...";
            }
            Text text = new Text(activityName + ", " + calendarActivities.get(k).getDate().toLocalTime());
            calendarActivityBox.getChildren().add(text);

            text.setOnMouseClicked(mouseEvent -> {
                // On Text clicked
                log.info("Clicked on text: " + text.getText());
            });
        }

        if (calendarActivities.size() > maxActivitiesToShow) {
            Text moreActivities = new Text("...");
            calendarActivityBox.getChildren().add(moreActivities);

            // Increase the translation to move the box down
            double additionalTranslationY = (rectangleHeight / 2) * 0.20 * (calendarActivities.size() - maxActivitiesToShow);
            calendarActivityBox.setTranslateY(calendarActivityBox.getTranslateY() + additionalTranslationY);
        }

        // Set maximum size constraints for the VBox
        double maxBoxWidth = rectangleWidth * 0.8;
        double maxBoxHeight = rectangleHeight * 0.65;
        calendarActivityBox.setMaxSize(maxBoxWidth, maxBoxHeight);

        // Set the translation and style
        double translationY = (rectangleHeight / 2) * 0.20;
        calendarActivityBox.setTranslateY(translationY);

        // Center the VBox horizontally within the StackPane
        double translationX = (rectangleWidth - maxBoxWidth) / 2;
        calendarActivityBox.setTranslateX(translationX);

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

    public void removeActivityFromMap(CalendarActivity activity) {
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




    @FXML
    public void addCalendarActivity(ActionEvent actionEvent) {
        // Open dialog screen to input data for the Activity
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Enter Activity");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField textField = new TextField();
        textField.setId("activityNameField");
        textField.setPromptText("Enter Activity");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setId("activityDate");

        // Comboboxes to pick a time
        ComboBox<Integer> hourCombo = new ComboBox<>();
        hourCombo.setId("hourCombo");
        ComboBox<Integer> minuteCombo = new ComboBox<>();
        minuteCombo.setId("minuteCombo");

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

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String activityName = textField.getText().trim();
            LocalDate date = datePicker.getValue();
            LocalTime time = LocalTime.of(hourCombo.getValue(), minuteCombo.getValue());
            LocalDateTime localDateTime = LocalDateTime.of(date, time);
            ZonedDateTime dateTime = ZonedDateTime.of(localDateTime, ZoneId.systemDefault());
            CalendarActivity activity = new CalendarActivity(dateTime, activityName);
            addActivityToMap(activity);
            log.info("Added activity: " + activity);
        }
    }



    public void addActivityToMap(CalendarActivity activity) {
        int month = activity.getDate().getMonthValue();

        List<CalendarActivity> activitiesForDay = activitiesMap.computeIfAbsent(month, k -> new ArrayList<>());

        // Add the new activity to the list
        activitiesForDay.add(activity);

        // Save activities map to file after adding a new activity
        saveActivitiesToFile(activitiesMap);

        // Update the activitiesMap with the modified list
        activitiesMap.put(month, activitiesForDay);
        log.info(activitiesMap.toString());

        // Draw Calendar with the appropriate calendarActivityMap
        drawCalendar();
    }


    public Label getCalendarLabel() {
        return calendarLabel;
    }

    public GridPane getCalendar() {
        return  calendar;
    }

    public ZonedDateTime getDateFocus() {
        return dateFocus;
    }

    public ZonedDateTime getToday() {
        return today;
    }

    public ComboBox<GermanMonth> getMonthCombo() {
        return monthCombo;
    }

    public ComboBox<Integer> getYearCombo() {
        return yearCombo;
    }

    public Map<Integer, List<CalendarActivity>> getActivities() {
        return activitiesMap;
    }
}