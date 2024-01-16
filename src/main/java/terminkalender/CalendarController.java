package terminkalender;


import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.URL;
import java.time.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class CalendarController implements Initializable {

    private static Logger log = LogManager.getLogger(CalendarController.class);

    ZonedDateTime dateFocus;
    ZonedDateTime today;

    Map<Integer, List<CalendarActivity>> activitiesMap;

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





    private void monthCombo(){
        // Populate months in the ComboBox
        List<String> monthNames = Arrays.stream(Month.values())
                .map(Month::toString)
                .collect(Collectors.toList());

        monthCombo.getItems().addAll(monthNames);
        log.info("Populate months in the ComboBox: " + monthNames);

        // Set default value to the current month
        monthCombo.setValue(ZonedDateTime.now().format(DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)));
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

        //List of activities for a given month
       /* Map<Integer, List<CalendarActivity>> calendarActivityMap = getCalendarActivitiesMonth(dateFocus );*/

        // Get the maximum number of days in the selected month
        int daysInMonth = dateFocus.getMonth().length(dateFocus.toLocalDate().isLeapYear());
        log.info("daysInMonth:"+ daysInMonth);

        // Get the day of the week for the first day of the month
        int startDayOfWeek = dateFocus.getDayOfWeek().getValue();
        log.info("startDayOfWeek:"+ startDayOfWeek);


        // Create a grid to represent the calendar days
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                StackPane stackPane = new StackPane();
                Rectangle rectangle = new Rectangle();


                // Calculate the width and height for each rectangle
                double rectangleWidth = (calendarWidth / 7) - strokeWidth - spacingH;
                double rectangleHeight = (calendarHeight / 6) - strokeWidth - spacingV;

                // Set the size of the rectangle
                rectangle.setWidth(rectangleWidth);
                rectangle.setHeight(rectangleHeight);
                //Style rectangle
                rectangle.setFill(Color.TRANSPARENT);
                rectangle.setStroke(Color.BLACK);
                rectangle.setStrokeWidth(strokeWidth);
                // Add the rectangle to the stackPane

                stackPane.getChildren().add(rectangle);

                GridPane.setConstraints(stackPane, j, i);


                // Display day numbers inside the rectangles
                int dayNumber = i * 7 + j - startDayOfWeek + 2;
                if (dayNumber >= 1 && dayNumber <= daysInMonth) {
                    Text text = new Text(String.valueOf(dayNumber));
                    // Set padding around the Text element
                    StackPane.setMargin(text, new Insets(5, 5, 5, 5));
                    StackPane.setAlignment(text, Pos.TOP_RIGHT);

                    // Check if the current day is today and set a different border color
                    ZonedDateTime today = ZonedDateTime.now();
                    ZonedDateTime currentDate = ZonedDateTime.of(dateFocus.getYear(), dateFocus.getMonthValue(), dayNumber, 0, 0, 0, 0, ZoneId.systemDefault());
                    if (today.toLocalDate().isEqual(currentDate.toLocalDate())) {
                        rectangle.setStroke(Color.RED); // You can use any color you prefer
                    } else {
                        rectangle.setStroke(Color.BLACK);
                    }

                    stackPane.getChildren().add(text);
                }

                // Add the stackPane to the calendar
                calendar.getChildren().add(stackPane);
            }

        }
    }
    private Map<Integer, List<CalendarActivity>> loadActivitiesFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("activities.dat"))) {
            return (Map<Integer, List<CalendarActivity>>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            log.error("Error loading activities from file", e);
            return new HashMap<>();
        }
    }




    private void saveActivitiesToFile(Map<Integer, List<CalendarActivity>> calendarActivityMap) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("activities.dat"))) {
            oos.writeObject(calendarActivityMap);
        } catch (IOException e) {
            log.error("Error saving activities to file", e);
        }
    }

    private Map<Integer, List<CalendarActivity>> createCalendarMap(List<CalendarActivity> calendarActivities) {
        Map<Integer, List<CalendarActivity>> calendarActivityMap = new HashMap<>();

        for (CalendarActivity activity: calendarActivities) {
            int activityDate = activity.getDate().getDayOfMonth();
            if(!calendarActivityMap.containsKey(activityDate)){
                calendarActivityMap.put(activityDate, List.of(activity));
            } else {
                List<CalendarActivity> OldListByDate = calendarActivityMap.get(activityDate);

                List<CalendarActivity> newList = new ArrayList<>(OldListByDate);
                newList.add(activity);
                calendarActivityMap.put(activityDate, newList);
            }
        }
        return  calendarActivityMap;
    }

    private void createCalendarActivity(List<CalendarActivity> calendarActivities, double rectangleHeight, double rectangleWidth, StackPane stackPane) {
        VBox calendarActivityBox = new VBox();
        for (int k = 0; k < calendarActivities.size(); k++) {
            if(k >= 2) {
                Text moreActivities = new Text("...");
                calendarActivityBox.getChildren().add(moreActivities);
                moreActivities.setOnMouseClicked(mouseEvent -> {
                    //On ... click print all activities for given date
                    System.out.println(calendarActivities);
                });
                break;
            }
            Text text = new Text(calendarActivities.get(k).getName() + ", " + calendarActivities.get(k).getDate().toLocalTime());
            calendarActivityBox.getChildren().add(text);
            text.setOnMouseClicked(mouseEvent -> {
                //On Text clicked
                System.out.println(text.getText());
            });
        }
        calendarActivityBox.setTranslateY((rectangleHeight / 2) * 0.20);
        calendarActivityBox.setMaxWidth(rectangleWidth * 0.8);
        calendarActivityBox.setMaxHeight(rectangleHeight * 0.65);
        calendarActivityBox.setStyle("-fx-background-color:GRAY");
        stackPane.getChildren().add(calendarActivityBox);
    }

    private Map<Integer, List<CalendarActivity>> getCalendarActivitiesMonth(ZonedDateTime dateFocus) {
        List<CalendarActivity> calendarActivities = new ArrayList<>();
        int year = dateFocus.getYear();
        int month = dateFocus.getMonth().getValue();
        return createCalendarMap(calendarActivities);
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
        monthCombo();
        yearCombo();
        handleDateSelection();
        drawCalendar();

        // Load activities map from file during initialization
        activitiesMap = loadActivitiesFromFile();
        // Perform any necessary operations with the loaded activities map
    }

        @FXML
    public void handleDateSelection() {
        // Get the selected month and year from ComboBoxes
        String selectedMonth = monthCombo.getValue();
        int selectedYear = yearCombo.getValue();


        dateFocus = ZonedDateTime.of(selectedYear, getMonthNumber(selectedMonth), 1, 0, 0, 0, 0, ZoneId.systemDefault());
        log.info("dateFocus:"+ dateFocus);
        // Create a formatted string to display
        String formattedDate = String.format("%s %d", selectedMonth, selectedYear);
        CalendarLabel.setText(formattedDate);
        drawCalendar();
    }


    @FXML

    public void addCalendarActivity(ActionEvent actionEvent) {
        //open dialog screen to input data for the Activity
        Dialog<CalendarActivity> dialog = new Dialog<>();
        dialog.setTitle("Dialog Test");
        dialog.setHeaderText("please specify");
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        TextField textField = new TextField("Day");
        DatePicker datePicker = new DatePicker(dateFocus.toLocalDate());

        //Comboboxes to pick a time
        ComboBox<Integer> hourCombo = new ComboBox();
        ComboBox<Integer> minuteCombo = new ComboBox();

        //Populate Comboboxes for Time
        for (int i = 0; i < 24 ; i++) {
            hourCombo.getItems().add(i);
        }
        for (int i = 0; i < 60 ; i++) {
            minuteCombo.getItems().add(i);
        }
        //set Value to current Time
        hourCombo.setValue(LocalTime.now().getHour());
       minuteCombo.setValue(LocalTime.now().getMinute());

       //add Content to dialogPane
        dialogPane.setContent(new VBox(8,textField,datePicker,hourCombo,minuteCombo));

        //Converts Data to Activity Object on press of the Ok button
        dialog.setResultConverter((ButtonType button) -> {
            if (button == ButtonType.OK) {
                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.of(hourCombo.getValue(),minuteCombo.getValue());

                LocalDateTime localDateTime = LocalDateTime.of(date,time);
              ZonedDateTime dateTime = ZonedDateTime.of(localDateTime,ZoneId.systemDefault());

              CalendarActivity activity = new CalendarActivity(dateTime,textField.getText());

                log.info(activity);
                return activity;

            }
            return null;
        });

        Optional<CalendarActivity> optionalCalendarActivity = dialog.showAndWait();
        optionalCalendarActivity.ifPresent((CalendarActivity activity)->{
            log.info(activity.getName(),activity.getDate());
        });





        }


    }



