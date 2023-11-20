package terminkalender;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;


import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

public class NoteController {

    // private static Logger log = LogManager.getLogger(NoteController.class);
    static FileChooser fileChooser = new FileChooser();

    @FXML
    private TextArea textArea;

    @FXML
    private Label counter;

    @FXML
    void textAreaTyped(KeyEvent event) {
        //Einblendung von Zeichen im Notizfenster
        ObservableList<CharSequence> list = textArea.getParagraphs();
        int par = list.size();
        String[] words = textArea.getText().split("\\s+");
        counter.setText("Zeile: "+ par +" | Wörter: " + words.length + " | Zeichen: "+ textArea.getLength());
    }
    @FXML
    public void importFile(MouseEvent mouseEvent) {

        FileChooser.ExtensionFilter extFilter =
                new FileChooser.ExtensionFilter("TXT files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        //Show save file dialog
        File file = fileChooser.showSaveDialog(null);

        if(file != null){
            try {
                FileWriter fileWriter = new FileWriter(file);
                fileWriter.write(textArea.getText());
                fileWriter.close();
            } catch (IOException ex) {
                //log.error("Fehler beim Speichern der Datei", ex);
            }
        }
    }
    @FXML
    public void exportFile(MouseEvent mouseEvent) {

        FileChooser.ExtensionFilter extFilter =
                new FileChooser.ExtensionFilter("TXT files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        //Show save file dialog
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                // Hier wird der Inhalt der Datei in die TextArea geladen
                String fileContent = new String(Files.readAllBytes(file.toPath()));
                textArea.setText(fileContent);

            } catch (IOException ex) {
                // log.error("Fehler beim Lesen der Datei", ex);
            }
        }
    }
}