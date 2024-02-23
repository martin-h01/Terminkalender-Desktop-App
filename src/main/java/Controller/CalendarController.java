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
    private ComboBox<Integer> yearCombo = new ComboBox<>();

    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Lädt die Aktivitäts-Map aus einer Datei während der Initialisierung
        activitiesMap = loadActivitiesFromFile();
        // Initialisiert die Auswahl für den Monat
        initMonthCombo();
        // Initialisiert die Auswahl für das Jahr
        initYearCombo();
        // Behandelt die Auswahl des Datums
        handleDateSelection();
    }

    private void initMonthCombo() {
        monthCombo.getItems().addAll(Arrays.asList(GermanMonth.values()));
        log.info("Populated months in the ComboBox: " + Arrays.asList(GermanMonth.values()));

        // Aktuellen Monat vom System beziehen
        LocalDate currentSystemDate = LocalDate.now();
        int currentMonthNumber = currentSystemDate.getMonthValue();

        // Finde den passenden deutschen Monat
        GermanMonth currentGermanMonth = GermanMonth.fromMonthNumber(currentMonthNumber);

        //Setze standardwert in ComboBox
        monthCombo.setValue(currentGermanMonth);
    }

    @FXML
    public void handleDateSelection() {
        // Hole den passenden Monat und Jahr
        GermanMonth selectedMonth = monthCombo.getValue();
        int selectedYear = yearCombo.getValue();

        // ZonedDateTime objekt aus obigen daten erstellen
        dateFocus = ZonedDateTime.of(selectedYear, selectedMonth.getMonthNumber(), 1, 0, 0, 0, 0, ZoneId.systemDefault());
        log.info("dateFocus:" + dateFocus);

        // Formattierte String Darstellung
        String formattedDate = String.format("%s %d", selectedMonth, selectedYear);
        calendarLabel.setText(formattedDate);

        //Kalender neuzeichnen
        drawCalendar();
    }

    private void initYearCombo() {
        //Beziehe aktuelles Jahr
        int currentYear = LocalDate.now().getYear();

        //ComboBox mit dem Letzen und den nächsten 3 jahren befüllen
        yearCombo.getItems().addAll(currentYear - 1, currentYear, currentYear + 1, currentYear + 2, currentYear + 3);

        //Standardwert auf aktuelles Jahr setzen
        yearCombo.setValue(currentYear);
        log.info("Set default year value");
    }


    public void drawCalendar() {
        // Löschen vorhandener Kalenderinhalte
        clearExistingContent();

        // Breite und Höhe des Kalenders erhalten
        double calendarWidth = calendar.getPrefWidth();
        double calendarHeight = calendar.getPrefHeight();

        // Kalenderaktivitäten für den Fokusmonat erhalten
        List<CalendarActivity> calendarActivities = getCalendarActivitiesMonth(dateFocus);
        log.info("Kalenderaktivitäten für " + dateFocus.getMonth());
        log.info(calendarActivities);

        // Maximales Datum des Monats erhalten
        int monthMaxDate = dateFocus.getMonth().length(dateFocus.toLocalDate().isLeapYear());
        log.info("Tage im Monat:" + monthMaxDate);

        // Starttag der Woche erhalten
        int startDayOfWeek = dateFocus.getDayOfWeek().getValue();
        log.info("Starttag der Woche:" + startDayOfWeek);

        // Offset für das Datum erhalten
        int dateOffset = ZonedDateTime.of(dateFocus.getYear(), dateFocus.getMonthValue(), 1, 0, 0, 0, 0, dateFocus.getZone()).getDayOfWeek().getValue();

        // Kalendergitter erstellen
        createCalendarGrid(calendarWidth, calendarHeight, dateOffset, monthMaxDate, startDayOfWeek, calendarActivities);
    }

    //Methode zum Löschen des existierenden Kalenderinhalts
    private void clearExistingContent() {
        calendar.getChildren().clear();
        log.info("cleared calendar");
    }

    /**
     * Erstellt das Raster für den Kalender mit den angegebenen Parametern.
     *
     * @param calendarWidth      Die Breite des Kalenders.
     * @param calendarHeight     Die Höhe des Kalenders.
     * @param dateOffset         Der Offset des ersten Tages im Monat.
     * @param monthMaxDate       Die maximale Anzahl von Tagen im Monat.
     * @param startDayOfWeek     Der Wochentag, an dem der Monat beginnt.
     * @param calendarActivities Die Liste der Kalenderaktivitäten.
     */
    private void createCalendarGrid(double calendarWidth, double calendarHeight, int dateOffset, int monthMaxDate, int startDayOfWeek, List<CalendarActivity> calendarActivities) {
        // Vorhandene Inhalte löschen
        clearExistingContent();

        // Schleife für die Zeilen des Kalendergrids
        for (int i = 0; i < 6; i++) {
            // Schleife für die Spalten des Kalendergrids
            for (int j = 0; j < 7; j++) {
                // StackPane für jedes Zellen-Rechteck im GridPane erstellen
                StackPane stackPane = createStackPane(calendarWidth, calendarHeight);

                // Das berechnete Datum für die Zelle erhalten
                int calculatedDate = (j + 1) + (7 * i);
                // Wenn das berechnete Datum im aktuellen Monat liegt
                if (calculatedDate > dateOffset && calculatedDate - dateOffset <= monthMaxDate) {
                    // Gültiges Datum verarbeiten
                    processValidDate(stackPane, calculatedDate, dateOffset, monthMaxDate, calendarActivities);
                    // Prüfen, ob das Datum heute ist und markieren
                    markToday(stackPane, calculatedDate, dateOffset);
                }

                // Die Position des StackPane im GridPane setzen
                GridPane.setConstraints(stackPane, j, i);
                // Den StackPane dem Kalender hinzufügen
                calendar.getChildren().add(stackPane);
            }
        }
    }

    /**
     * Erstellt und gibt einen StackPane zurück.
     *
     * @param calendarWidth  Die Breite des Kalenders.
     * @param calendarHeight Die Höhe des Kalenders.
     * @return Der erstellte StackPane.
     */
    private StackPane createStackPane(double calendarWidth, double calendarHeight) {
        // Ein neues StackPane erstellen
        StackPane stackPane = new StackPane();

        // Ein Rechteck erstellen und dessen Abmessungen basierend auf der Kalenderbreite und -höhe festlegen
        Rectangle rectangle = createRectangle(calendarWidth, calendarHeight);

        // Das Rechteck zum StackPane hinzufügen
        stackPane.getChildren().add(rectangle);

        // Den erstellten StackPane zurückgeben
        return stackPane;
    }

    /**
     * Erstellt ein Rechteck mit der angegebenen Breite und Höhe und gibt es zurück.
     *
     * @param calendarWidth  Die Breite des Rechtecks.
     * @param calendarHeight Die Höhe des Rechtecks.
     * @return Das erstellte Rechteck.
     */
    private Rectangle createRectangle(double calendarWidth, double calendarHeight) {
        // Ein neues Rechteck erstellen
        Rectangle rectangle = new Rectangle();
        // Die Füllfarbe des Rechtecks auf transparent setzen
        rectangle.setFill(Color.TRANSPARENT);
        // Die Randfarbe des Rechtecks auf Schwarz setzen
        rectangle.setStroke(Color.BLACK);
        // Die Breite des Rechteckrahmens auf 1 Pixel setzen
        rectangle.setStrokeWidth(1);

        // Die Breite des Rechtecks berechnen
        double rectangleWidth = (calendarWidth / 7) - 1 - calendar.getHgap();
        // Die berechnete Breite dem Rechteck zuweisen
        rectangle.setWidth(rectangleWidth);
        // Die Höhe des Rechtecks berechnen
        double rectangleHeight = (calendarHeight / 6) - 1 - calendar.getVgap();
        // Die berechnete Höhe dem Rechteck zuweisen
        rectangle.setHeight(rectangleHeight);

        // Das erstellte Rechteck zurückgeben
        return rectangle;
    }

    /**
     * Verarbeitet das gültige Datum und fügt es dem StackPane hinzu.
     *
     * @param stackPane          Der StackPane, zu dem das Datum hinzugefügt wird.
     * @param calculatedDate     Das berechnete Datum.
     * @param dateOffset         Der Offset des ersten Tages im Monat.
     * @param monthMaxDate       Die maximale Anzahl von Tagen im Monat.
     * @param calendarActivities Die Liste der Kalenderaktivitäten.
     */
    private void processValidDate(StackPane stackPane, int calculatedDate, int dateOffset, int monthMaxDate, List<CalendarActivity> calendarActivities) {
        // Berechnetes Datum erhalten
        int currentDate = calculatedDate - dateOffset;

        // Textobjekt für das Datum erstellen
        Text date = new Text(String.valueOf(currentDate));

        // Ausrichtung des Datums auf die obere linke Ecke des StackPane setzen
        StackPane.setAlignment(date, Pos.TOP_LEFT);

        // Vertikale Position des Texts festlegen
        double textTranslationY = stackPane.getHeight() * 1;
        double textPadding = 5.0; // Anpassen der Polsterung nach Bedarf
        date.setTranslateY(textTranslationY + textPadding);
        date.setTranslateX(textPadding);

        // Das Datum dem StackPane hinzufügen
        stackPane.getChildren().add(date);

        // Kalenderaktivitäten für das aktuelle Datum abrufen
        List<CalendarActivity> activitiesForDate = calendarActivities.stream()
                .filter(activity -> activity.getDate().getDayOfMonth() == currentDate)
                .collect(Collectors.toList());

        // Wenn Aktivitäten für das aktuelle Datum vorhanden sind, diese dem StackPane hinzufügen
        if (!activitiesForDate.isEmpty()) {
            createCalendarActivity(activitiesForDate, stackPane.getHeight(), stackPane.getWidth(), stackPane);
        }
    }


    /**
     * Markiert das heutige Datum, falls es sich im aktuellen Monat befindet.
     *
     * @param stackPane      Der StackPane, der das Datum darstellt.
     * @param calculatedDate Das berechnete Datum.
     * @param dateOffset     Der Offset des ersten Tages im Monat.
     */
    private void markToday(StackPane stackPane, int calculatedDate, int dateOffset) {
        int currentDate = calculatedDate - dateOffset;

        // Überprüfen, ob das Datum heute ist und sich im aktuellen Monat befindet
        if (today.getYear() == dateFocus.getYear() &&
                today.getMonth() == dateFocus.getMonth() &&
                today.getDayOfMonth() == currentDate) {

            // Den Rahmen des Rechtecks ändern, um das heutige Datum zu markieren
            Rectangle rectangle = (Rectangle) stackPane.getChildren().get(0);
            rectangle.setStrokeWidth(rectangle.getStrokeWidth() + 0.5); // Rahmenbreite erhöhen
            rectangle.setStroke(Color.RED); // Rahmenfarbe auf Rot setzen
        }
    }


    /**
     * Lädt Aktivitäten aus einer Datei.
     *
     * @return Eine Map, die Aktivitäten für jeden Tag enthält.
     */
    Map<Integer, List<CalendarActivity>> loadActivitiesFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("src/main/java/terminkalender/activities.dat"))) {

            // Aktivitäten aus der Datei laden
            log.info("Aktivitäten aus der Datei geladen");
            return (Map<Integer, List<CalendarActivity>>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // Fehler beim Laden der Aktivitäten aus der Datei behandeln
            log.error("Fehler beim Laden der Aktivitäten aus der Datei", e);
            return new HashMap<>(); // Eine leere Map zurückgeben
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

    /**
     * Erstellt eine Ansicht für Kalenderaktivitäten und fügt sie dem übergebenen StackPane hinzu.
     *
     * @param calendarActivities Eine Liste von Kalenderaktivitäten.
     * @param rectangleHeight    Die Höhe des Rechtecks, das den Tag im Kalender darstellt.
     * @param rectangleWidth     Die Breite des Rechtecks, das den Tag im Kalender darstellt.
     * @param stackPane          Der StackPane, zu dem die Aktivitätsansicht hinzugefügt werden soll.
     */
    private void createCalendarActivity(List<CalendarActivity> calendarActivities, double rectangleHeight, double rectangleWidth, StackPane stackPane) {
        // VBox für die Anzeige der Aktivitäten erstellen
        VBox calendarActivityBox = new VBox();

        // Maximale Anzahl von anzuzeigenden Aktivitäten festlegen
        int maxActivitiesToShow = 2;
        int activitiesToShow = Math.min(maxActivitiesToShow, calendarActivities.size());

        // Für jede anzuzeigende Aktivität eine Textansicht erstellen und zur VBox hinzufügen
        for (int k = 0; k < activitiesToShow; k++) {
            String activityName = calendarActivities.get(k).getName();
            // Wenn der Aktivitätsname mehr als 9 Zeichen hat, kürzen und "..." anhängen
            if (activityName.length() > 9) {
                activityName = activityName.substring(0, 6) + "...";
            }
            Text text = new Text(activityName + ", " + calendarActivities.get(k).getDate().toLocalTime());
            calendarActivityBox.getChildren().add(text);

            // Ereignisbehandlung für Klicks auf den Text hinzufügen
            text.setOnMouseClicked(mouseEvent -> {
                // Bei Klick auf den Text
                log.info("Auf Text geklickt: " + text.getText());
            });
        }

        // Wenn es mehr Aktivitäten gibt als angezeigt werden können, "..." hinzufügen
        if (calendarActivities.size() > maxActivitiesToShow) {
            Text moreActivities = new Text("...");
            calendarActivityBox.getChildren().add(moreActivities);

            // Zusätzliche Translation hinzufügen, um die Box nach unten zu verschieben
            double additionalTranslationY = (rectangleHeight / 2) * 0.20 * (calendarActivities.size() - maxActivitiesToShow);
            calendarActivityBox.setTranslateY(calendarActivityBox.getTranslateY() + additionalTranslationY);
        }

        // Maximale Größenbeschränkungen für die VBox festlegen
        double maxBoxWidth = rectangleWidth * 0.8;
        double maxBoxHeight = rectangleHeight * 0.65;
        calendarActivityBox.setMaxSize(maxBoxWidth, maxBoxHeight);

        // Translation und Stil festlegen
        double translationY = (rectangleHeight / 2) * 0.20;
        calendarActivityBox.setTranslateY(translationY);

        // Die VBox horizontal zentrieren
        double translationX = (rectangleWidth - maxBoxWidth) / 2;
        calendarActivityBox.setTranslateX(translationX);

        // Hintergrundfarbe für die VBox festlegen
        calendarActivityBox.setStyle("-fx-background-color:GRAY");

        // Ereignisbehandlung für Klicks auf den StackPane hinzufügen
        stackPane.setOnMouseClicked(mouseEvent -> showAllActivitiesDialog(calendarActivities));
        log.info("Auf Textaktivitätsfenster geklickt");
        // Die VBox zum StackPane hinzufügen
        stackPane.getChildren().add(calendarActivityBox);
    }


    /**
     * Zeigt ein Dialogfenster mit allen Aktivitäten für den Tag an.
     *
     * @param calendarActivities Die Liste der Kalenderaktivitäten für den Tag.
     */
    private void showAllActivitiesDialog(List<CalendarActivity> calendarActivities) {
        // Dialogfenster erstellen
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Alle Aktivitäten für den Tag");
        dialog.setHeaderText("Alle Aktivitäten für den ausgewählten Tag:");

        // Inhaltsbereich erstellen
        VBox content = new VBox();
        content.setSpacing(10);

        // Liste von CheckBoxes für die Aktivitäten erstellen
        List<CheckBox> checkBoxes = new ArrayList<>();

        // Für jede Aktivität eine CheckBox erstellen und zur VBox hinzufügen
        for (CalendarActivity activity : calendarActivities) {
            CheckBox checkBox = new CheckBox(activity.getName() + ", " + activity.getDate().toLocalTime());
            checkBoxes.add(checkBox);
            content.getChildren().add(checkBox);
        }

        // Schaltflächen für den Dialog erstellen
        ButtonType deleteButton = new ButtonType("Löschen", ButtonBar.ButtonData.OK_DONE);
        ButtonType closeButton = new ButtonType("Schließen", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(deleteButton, closeButton);

        // Inhaltsbereich des Dialogs festlegen
        dialog.getDialogPane().setContent(content);

        // Ergebniskonverter für den Dialog festlegen
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == deleteButton) {
                // Behandlung des Klicks auf die Löschen-Schaltfläche
                handleDeleteActivities(checkBoxes, calendarActivities);
            }
            return null;
        });

        // Dialog anzeigen
        dialog.showAndWait();
    }


    /**
     * Behandelt das Löschen ausgewählter Aktivitäten.
     *
     * @param checkBoxes         Die Liste der CheckBoxes, die die Aktivitäten repräsentieren.
     * @param calendarActivities Die Liste der Kalenderaktivitäten.
     */
    private void handleDeleteActivities(List<CheckBox> checkBoxes, List<CalendarActivity> calendarActivities) {
        // Iterator für CheckBoxes und Aktivitäten erstellen
        Iterator<CheckBox> checkBoxIterator = checkBoxes.iterator();
        Iterator<CalendarActivity> activityIterator = calendarActivities.iterator();

        // Solange beide Iteratoren Elemente haben
        while (checkBoxIterator.hasNext() && activityIterator.hasNext()) {
            // Aktuelle CheckBox und Aktivität erhalten
            CheckBox checkBox = checkBoxIterator.next();
            CalendarActivity activity = activityIterator.next();

            // Wenn die CheckBox ausgewählt ist
            if (checkBox.isSelected()) {
                // Aktivität aus der Liste entfernen
                removeActivityFromMap(activity);
            }
        }

        // Den Kalender neu zeichnen, nachdem die Aktivitäten entfernt wurden
        drawCalendar();
    }

    /**
     * Entfernt eine Aktivität aus der Aktivitätenkarte.
     *
     * @param activity Die zu entfernende Kalenderaktivität.
     */
    public void removeActivityFromMap(CalendarActivity activity) {
        // Monat der Aktivität erhalten
        int month = activity.getDate().getMonthValue();

        // Aktivitätenliste für den Monat erhalten
        List<CalendarActivity> activitiesForDay = activitiesMap.get(month);

        // Wenn es Aktivitäten für den Monat gibt
        if (activitiesForDay != null) {
            // Aktivität aus der Liste entfernen
            activitiesForDay.remove(activity);

            // Aktivitätenkarte in Datei speichern, nachdem eine Aktivität entfernt wurde
            saveActivitiesToFile(activitiesMap);

            // Aktualisieren der Aktivitätenkarte mit der geänderten Liste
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


    /**
     * Öffnet ein Dialogfeld, um Daten für die Aktivität einzugeben, und fügt die eingegebene Aktivität hinzu.
     *
     * @param actionEvent Das ActionEvent, das den Methodenaufruf ausgelöst hat.
     */
    @FXML
    public void addCalendarActivity(ActionEvent actionEvent) {
        // Öffnet ein Dialogfeld, um Daten für die Aktivität einzugeben
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Aktivität eingeben");

        // DialogPane erstellen
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Textfeld für den Aktivitätsnamen erstellen
        TextField textField = new TextField();
        textField.setId("activityNameField");
        textField.setPromptText("Aktivität eingeben");

        // DatePicker für das Datum der Aktivität erstellen
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setId("activityDate");

        // ComboBoxes für die Auswahl der Uhrzeit erstellen
        ComboBox<Integer> hourCombo = new ComboBox<>();
        hourCombo.setId("hourCombo");
        ComboBox<Integer> minuteCombo = new ComboBox<>();
        minuteCombo.setId("minuteCombo");

        // ComboBoxes für die Uhrzeit befüllen
        for (int i = 0; i < 24; i++) {
            hourCombo.getItems().add(i);
        }
        for (int i = 0; i < 60; i++) {
            minuteCombo.getItems().add(i);
        }
        // Standardwert auf die aktuelle Zeit setzen
        hourCombo.setValue(LocalTime.now().getHour());
        minuteCombo.setValue(LocalTime.now().getMinute());

        // Inhalte zum DialogPane hinzufügen
        VBox content = new VBox(8, textField, datePicker);

        // Stunden- und Minuten-ComboBoxes in dieselbe Zeile platzieren
        HBox timeBox = new HBox(4, hourCombo, new Label(":"), minuteCombo);
        content.getChildren().add(timeBox);

        dialogPane.setContent(content);

        // Benutzerdefinierte Buttonbehandlung einrichten
        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);

        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            // Behandlung des Klicks auf die OK-Schaltfläche
            String activityName = textField.getText().trim();
            if (activityName.isEmpty()) {
                // Warnmeldung anzeigen, wenn der Aktivitätsname leer ist
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Warnung");
                alert.setHeaderText(null);
                alert.setContentText("Aktivitätsname darf nicht leer sein!");
                alert.showAndWait();
                event.consume(); // Verbraucht das Ereignis, um zu verhindern, dass das Dialogfeld geschlossen wird
            } else {
                // Fortfahren mit der Behandlung des Klicks auf die OK-Schaltfläche
                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.of(hourCombo.getValue(), minuteCombo.getValue());
                LocalDateTime localDateTime = LocalDateTime.of(date, time);
                ZonedDateTime dateTime = ZonedDateTime.of(localDateTime, ZoneId.systemDefault());
                CalendarActivity activity = new CalendarActivity(dateTime, activityName);
                addActivityToMap(activity);
                log.info("Aktivität hinzugefügt: " + activity);
            }
        });

        // Dialog anzeigen
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Die Aktivität wird bereits im Event-Filter hinzugefügt, wenn die OK-Schaltfläche geklickt wird
        }
    }


    /**
     * Fügt eine Aktivität der Aktivitätskarte hinzu und aktualisiert dann den Kalender.
     *
     * @param activity Die Aktivität, die hinzugefügt werden soll.
     */
    public void addActivityToMap(CalendarActivity activity) {
        // Monat der Aktivität erhalten
        int month = activity.getDate().getMonthValue();

        // Liste der Aktivitäten für den Tag erhalten oder eine neue Liste erstellen, falls nicht vorhanden
        List<CalendarActivity> activitiesForDay = activitiesMap.computeIfAbsent(month, k -> new ArrayList<>());

        // Neue Aktivität zur Liste hinzufügen
        activitiesForDay.add(activity);

        // Aktivitätskarte in Datei speichern, nachdem eine neue Aktivität hinzugefügt wurde
        saveActivitiesToFile(activitiesMap);

        // Aktualisiere die Aktivitätskarte mit der modifizierten Liste
        activitiesMap.put(month, activitiesForDay);
        log.info(activitiesMap.toString());

        // Kalender mit der entsprechenden Aktivitätskarte zeichnen
        drawCalendar();
    }


    public Label getCalendarLabel() {
        return calendarLabel;
    }

    public GridPane getCalendar() {
        return calendar;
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