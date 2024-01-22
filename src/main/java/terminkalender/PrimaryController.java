package terminkalender;


import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;


public class PrimaryController implements Initializable {

    Key key = new Key();
    private Logger log = LogManager.getLogger(PrimaryController.class);

    @FXML protected ImageView closeButton;
    @FXML protected Button close;
    @FXML protected ImageView icon, minimizeIcon;
    @FXML protected Text txtcountry, txttemp, txtregion;
    @FXML protected BorderPane view;

    @FXML protected ToggleButton darkModeButton;


    String defaultCity;
    @FXML public void close(ActionEvent event){
        Stage stage = (Stage) close.getScene().getWindow();
            stage.close();
    }
    @FXML
    public void viewNote(MouseEvent mouseEvent) {
        log.info("Notiz fenster aufgerufen!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/noteWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void changeCityButton(MouseEvent mouseEvent) {
        log.info("Change City von Seite");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/changeCity.fxml"));
            //Scene scene = new Scene(loader.load());
            Node page = loader.load();
            view.setCenter(page);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    void playSound(ActionEvent event) {
        SoundThread soundThread = new SoundThread();
        soundThread.init("/sounds/mouseclick.mp3");

        // Starte einen neuen Thread und führe die run()-Methode darin aus
        new Thread(soundThread).start();
    }

    private boolean isDarkMode = false;

    @FXML
    void toggleDarkMode(ActionEvent event) {
        isDarkMode = !isDarkMode; // Umschalten zwischen Dark Mode und Light Mode

        if (isDarkMode) {
            view.getStylesheets().clear(); // Lösche alle vorher geladenen Stylesheets
            view.getStylesheets().add(getClass().getResource("/styles/mode.css").toExternalForm());
        } else {
            view.getStylesheets().clear(); // Lösche alle vorher geladenen Stylesheets
            view.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        }
    }

    public void openCalendar(MouseEvent mouseEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/calendarWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void sync() throws IOException {

        List<String> listOfStrings = new ArrayList<String>();
        String filename = "src/main/java/terminkalender/weatherlog.txt";
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line = reader.readLine();

        while (line != null) {
            listOfStrings.add(line);
            line = reader.readLine();
        }
        String[] lastCityInTxt = listOfStrings.toArray(new String[0]);
        defaultCity = lastCityInTxt[lastCityInTxt.length - 1];
    }

    public void findcity() throws IOException {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://weatherapi-com.p.rapidapi.com/current.json?q=" + defaultCity))
                    .header("X-RapidAPI-Key", key.key)
                    .header("X-RapidAPI-Host", "weatherapi-com.p.rapidapi.com")
                    .method("GET", HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

            String cleanedResponse = response.body().toString().replaceAll("[{}\\\",:/]", " ");

            if (cleanedResponse.contains("error")) {
                cleanedResponse = "City not found, please make sure you have not mistyped";
                System.err.println(cleanedResponse);
                return;
            }
            System.out.println(cleanedResponse);

            String[] cityInfoArray = cleanedResponse.split("\\s+");
            System.out.println(Arrays.toString(cityInfoArray));

            String country;
            String cityname;
            String temp;
            String weather;

            for (int i = 0; i < cityInfoArray.length - 1; i++) {
                if (cityInfoArray[i].equals("name")) {
                    cityname = cityInfoArray[i + 1];
                    txtregion.setText(cityname);
                }
                if (cityInfoArray[i].equals("country")) {
                    country = cityInfoArray[i + 1];
                    txtcountry.setText(country);
                }
                if (cityInfoArray[i].equals("temp_c")) {
                    temp = cityInfoArray[i + 1];
                    txttemp.setText(temp);
                }
                if (cityInfoArray[i].equals("text")) {
                    weather = cityInfoArray[i+1];
                    System.out.println(weather);}

                if (cityInfoArray[i].equals("Partly") && cityInfoArray[i+1].equals("Sunny")) {
                    weather = cityInfoArray[i+1];
                    System.out.println(weather);
                    icon.setImage(new Image(getClass().getResource("/weatherIcons/sunny.gif").toString()));
                }
                /*
//clear, partly cloudy, partly


                if (cityInfoArray[i].equals("text") && cityInfoArray[i+1].equals("Sunny")) {
                    weather = cityInfoArray[i+1];
                    System.out.println(weather);
                    icon.setImage(new Image(getClass().getResource("/weatherIcons/sunny.gif").toString()));
                }
                else if (cityInfoArray[i].equals("text") && cityInfoArray[i+1].equals("Sunny")) {
                    weather = cityInfoArray[i+1];
                    System.out.println(weather);
                    icon.setImage(new Image(getClass().getResource("/weatherIcons/sunny.gif").toString()));
                    break;
                }*/
            }
        } catch (InterruptedException e) {
            System.err.println("Error");
        }
    }
    @FXML
    void closeApp(MouseEvent event) {

        log.info("Anwendung wurde geschlossen.");
        Platform.exit();
    }
    @FXML
    void minimizeApp(MouseEvent event) {

        Stage stage = (Stage) minimizeIcon.getScene().getWindow();
        stage.setIconified(true);
        log.info("Anwendung wurde minimiert.");
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            sync();
            findcity();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}


