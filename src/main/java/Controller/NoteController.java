package Controller;

import Interface.NoteControllerInterface;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class NoteController implements Initializable, NoteControllerInterface {
    private static Logger log = LogManager.getLogger(NoteController.class);
    static FileChooser fileChooser = new FileChooser();
    protected String selectedFileName;

    @FXML
    protected Button saveButton;
    @FXML
    protected ListView<String> listNotes;
    @FXML
    protected TextArea textArea;
    @FXML private Label counter;

    @FXML
    public void textAreaTyped(KeyEvent event) {
        //Einblendung von Zeichen im Notizfenster
        ObservableList<CharSequence> list = textArea.getParagraphs();
        int par = list.size();
        String[] words = textArea.getText().split("\\s+");
        counter.setText("Zeile: " + par + " | Wörter: " + words.length + " | Zeichen: " + textArea.getLength());
    }



    @FXML
    public void importFile(MouseEvent mouseEvent) {

        FileChooser.ExtensionFilter extFilter =
                new FileChooser.ExtensionFilter("TXT files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        // Anzeige des Speichers Dialogfensters
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try {
                // Hier wird der Inhalt der Datei in die TextArea geladen
                String fileContent = new String(Files.readAllBytes(file.toPath()));
                textArea.setText(fileContent);
                log.info("Datei erforgreich importiert!");

            } catch (IOException ex) {
                log.error("Fehler beim Lesen der Datei", ex);
            }
        }
    }



    @FXML
    public void exportFile(MouseEvent mouseEvent) {

        FileChooser.ExtensionFilter extFilter =
                new FileChooser.ExtensionFilter("TXT files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        // Anzeige des Speichers Dialogfensters
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                FileWriter fileWriter = new FileWriter(file);
                fileWriter.write(textArea.getText());
                fileWriter.close();

            } catch (IOException ex) {
                log.error("Fehler beim Speichern der Datei", ex);
            }
        }
    }



    @FXML
    public void saveFile(MouseEvent event) {

        if("Speichern".equals(saveButton.getText())) {
            String content = textArea.getText();

            if (!content.isEmpty()) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Dateinamen eingeben");
                dialog.setHeaderText(null);
                dialog.setContentText("Geben Sie einen Dateinamen ein:");

                Optional<String> result = dialog.showAndWait();

                if (result.isPresent()) {
                    String fileName = result.get();

                    // Speichern Sie die Datei im Ordner "notes" im Arbeitsverzeichnis
                    File file = new File("src/main/resources/notes", fileName);

                    try (FileWriter writer = new FileWriter(file)) {
                        writer.write(content);
                        listNotes.getItems().add(file.getName());
                        log.info("Datei erfolgreich gespeichert");
                        textArea.deleteText(0,textArea.getLength()); //Eingabefeld zurücksetzen nachdem Speichern einer Datei
                    } catch (IOException e) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Fehler beim Speichern");
                        alert.setHeaderText(null);
                        alert.setContentText("Es gab einen Fehler beim Speichern der Datei: " + e.getMessage());
                        alert.showAndWait();
                    }
                } else {
                    // Fehler, wenn kein Dateiname eingegeben wurde
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Fehler beim Speichern");
                    alert.setHeaderText(null);
                    alert.setContentText("Es wurde kein Dateiname eingegeben.");
                    alert.showAndWait();
                }
            } else {
                // Fehler, wenn der Inhalt leer ist
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Fehler beim Speichern");
                alert.setHeaderText(null);
                alert.setContentText("Bitte geben Sie Text ein, bevor Sie speichern.");
                alert.showAndWait();
            }


        } else if("Löschen".equals(saveButton.getText())){
            deleteSelectedFile();
        }
    }


    protected void deleteSelectedFile() {
        if (selectedFileName != null) {
            String filePath = "src/main/resources/notes/" + selectedFileName;
            Path path = Paths.get(filePath);

            try {
                Files.delete(path);
                // ListView aktualisieren, um die gelöschte Datei zu entfernen
                listNotes.getItems().remove(selectedFileName);
                textArea.clear();
                saveButton.setText("Speichern");
                log.info(selectedFileName + " Textdatei erfolgreich gelöscht");
            } catch (IOException ex) {
                ex.printStackTrace();

            }
        }
    }


    public void initialize(URL url, ResourceBundle resourceBundle) {

        File notesFolder = new File("src/main/resources/notes");
        String[] noteFiles = notesFolder.list();

        //Alle gespeicherten TXT Datein in der ListView ausgeben
        listNotes.getItems().addAll(noteFiles);

        //Eventhandler für ausgewählte TXT Datein in der ListView
        listNotes.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {

            if (newValue != null) {
                selectedFileName = newValue;
                String filePath = "src/main/resources/notes/" + newValue;
                Path path = Paths.get(filePath);

                String txtContent = null;
                try {
                    txtContent = new String(Files.readAllBytes(path));
                    textArea.setText(txtContent);

                } catch (IOException ex) {
                    log.error("Fehler beim Ausgeben der Datei");
                }

                log.info("Ausgewähltes Element: " + newValue);

                // Überprüfen, ob der Text in der TextArea unverändert ist
                if (textArea.getText().equals(txtContent)) {
                    // Text unverändert, Button zu "Löschen" ändern
                    saveButton.setText("Löschen");
                } else {
                    // Text wurde geändert, Button zu "Speichern" ändern
                    saveButton.setText("Speichern");
                }
            }

        });

        // Button zu "Speichern" ändern, wenn der Text in der TextArea geändert wurde
        textArea.textProperty().addListener((observable, oldValue, newValue) -> {
            saveButton.setText("Speichern");
        });
    }







}

