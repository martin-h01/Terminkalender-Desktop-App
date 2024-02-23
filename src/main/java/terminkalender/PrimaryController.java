package terminkalender;

import Interface.NavigationController;
import Interface.WeatherOutput;
import WeatherJSON.JsonObjects;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

public class PrimaryController implements Initializable, WeatherOutput, NavigationController {

    ObjectMapper jsonMapper = new ObjectMapper();
    Key key = new Key();
    private static Logger log = LogManager.getLogger(PrimaryController.class);

    @FXML protected ImageView closeButton;
    @FXML protected ImageView weatherIcon;
    @FXML protected ImageView minimizeIcon;
    @FXML protected Text txtcountry, txttemp, txtregion;
    @FXML protected BorderPane view;
    @FXML protected Label time;
    protected boolean isDarkMode = false;

    protected String defaultCity;
    protected double ScreenPositionX;
    protected double ScreenPositionY;


    /************************************************** Navigationsleiste-Methoden ***********************************************************/
    public void openCalendar(MouseEvent mouseEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/calendarWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            log.error("Öffnen des Kalenders fehlgeschlagen",e);
        }
    }

    @FXML
    public void openChat(MouseEvent event) {

        log.info("Chat wurde geöffnet");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/chatWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            log.error("Öffnen des Chats fehlgeschlagen",e);
        }

    }

    @FXML
    public void openNote(MouseEvent mouseEvent) {
        log.info("Notizfenster aufgerufen!");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/noteWindow.fxml"));
            Node page2 = loader.load();
            view.setCenter(page2);

        } catch (IOException e) {
            log.error("Öffnen des Notizfensters fehlgeschlagen",e);;
        }
    }

    @FXML
    public void closeApp(MouseEvent event) { //durch drücken des roten "Schließen" Button oben rechts in der Applikation, wird diese geschlossen
        Platform.exit();
        log.info("Anwendung wurde geschlossen.");
    }
    @FXML
    public void minimizeApp(MouseEvent event) { //durch drücken des gelben "Minimieren" Button oben rechts in der Applikation, wird diese geschlossen
        Stage stage = (Stage) minimizeIcon.getScene().getWindow();
        stage.setIconified(true);
        log.info("Anwendung wurde minimiert.");
    }

    @FXML // Programmfenster verschiebbar
    public void borderpane_dragged(MouseEvent event) {
        Stage stage = (Stage) view.getScene().getWindow();
        stage.setY(event.getScreenY() - ScreenPositionY);
        stage.setX(event.getScreenX() - ScreenPositionX);
    }
    @FXML // Hole Mauszeigerposition
    public void borderpane_pressed(MouseEvent event) {
        ScreenPositionX = event.getSceneX();
        ScreenPositionY = event.getSceneY();
    }

    @FXML
    public void changeCityButton(MouseEvent mouseEvent) {

        log.info("Change City Scene opened");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/changeCity.fxml"));
            Node page = loader.load();
            view.setCenter(page);

            WeatherChange controller = loader.getController();
            controller.cityInfo(txtcountry, txttemp, txtregion, time, weatherIcon, controller.weatherCondition);

        } catch (IOException e) {
            log.error("Ändern der Stadt fehlgeschlagen!",e);
        }
    }

    @FXML
    void toggleDarkMode(ActionEvent event) {
        isDarkMode = !isDarkMode; // Wechsel zwischen Darkmode und Lightmode

        if (isDarkMode) {
            view.getStylesheets().clear(); // Delete previous Stylesheets
            view.getStylesheets().add(getClass().getResource("/styles/Darkmode.css").toExternalForm());
        } else {
            view.getStylesheets().clear(); // Delete previous Stylesheets
            view.getStylesheets().add(getClass().getResource("/styles/Lightmode.css").toExternalForm());
        }
    }

    @FXML
    void playSound(ActionEvent event) {
        SoundThread soundThread = new SoundThread();

        // Laden der Sounddatei
        InputStream input = getClass().getResourceAsStream("/sounds/mouseclick.wav");

        // Starten eines neuen threads und run
        new Thread(() -> {
            soundThread.init(input);
            soundThread.run();
        }).start();
    }

    /*********************************************************** Wetter-API Logik ****************************************************************************/

    public void readCity() throws IOException { //liest den letzten Eintrag/Zeile in der weatherlog.txt

        Random generator = new Random();
        String[] randomCityList = {"berlin", "paris", "amsterdam", "barcelona", "lissabon", "brüssel", "tirana", "sofia", "kopenhagen", "athen", "istanbul", "helsinki", "stockholm", "london"};
        //Liste einiger Hauptstädte Europas aus den zufällig ausgewählt wird, wenn die Applikation zum ersten Mal ausgeführt wird/die weatherog.txt leer ist
        int randomCity = generator.nextInt(randomCityList.length); //ermöglicht Auswahl eines Zufallsindexes aus dem randomCityList array

        List<String> listOfStrings = new ArrayList<>();
        String filename = "src/main/resources/weatherlog/weatherlog.txt";

        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line = reader.readLine();

        while (line != null) {
            listOfStrings.add(line);
            line = reader.readLine();
        }
        String[] lastCityInTxt = listOfStrings.toArray(new String[0]);
        if(listOfStrings.size() == 0){
            defaultCity = randomCityList[randomCity];
            log.info("Zufällig ausgewählte Stadt: " + defaultCity);
            //wenn die weatherlog.txt leer ist, dann soll zufällig eine Stadt für die Wetterinformation ausgewählt und der Variable defaultCity zugewiesen werden
            try
            {
                FileWriter fw = new FileWriter("src/main/resources/weatherlog/weatherlog.txt",true); //"true" ermöglicht es neue Daten anzuhängen
                fw.write("\n" + defaultCity + "\n");
                fw.close();
            }
            catch(IOException ioe)
            {   System.err.println("IOException: " + ioe.getMessage()); }
        }else{
            defaultCity = lastCityInTxt[lastCityInTxt.length - 1]; //falls weatherlog.txt nicht leer ist, letzten Wert in der weatherlog.txt auslesen und anzeigen
            log.info("Ausgelesene Stadt aus der weatherlog.txt: " + defaultCity);
        }
    }
    public void displayCityData() throws IOException { //macht den Abruf zur Wetter API und setzt die Parameter enstsprechend der Stadt
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://weatherapi-com.p.rapidapi.com/current.json?q=" + defaultCity))
                    .header("X-RapidAPI-Key", key.key)
                    .header("X-RapidAPI-Host", "weatherapi-com.p.rapidapi.com")
                    .method("GET", HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            log.info("Alle über die API erhaltenen Stadtinformationen: " + response.body());

            var jsonresp = jsonMapper.readValue(response.body(), JsonObjects.class);

            txtregion.setText(jsonresp.getLocation().getName()); //die labels,die mit den Daten aus der API Response
            txtcountry.setText(jsonresp.getLocation().getCountry()); //aktualisiert werden und links in der Applikation angezeigt werden
            txttemp.setText(jsonresp.getCurrent().getTempC() + "°C");
            time.setText(jsonresp.getLocation().getLocaltime());

            String weatherCondition = jsonresp.getCurrent().getCondition().getText();
            log.info("Wetterzustand für Gifanzeige: " + weatherCondition);
            if(weatherCondition.contains("rain")){
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/rainy.gif"));
            }else if(weatherCondition.contains("Clear")){
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/clear.gif"));
            }else if(weatherCondition.contains("Cloudy")){
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/partlyCloudy.gif"));
            }else if(weatherCondition.contains("thunder")) {
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/thunder.gif"));
            }else if(weatherCondition.contains("snow")) {
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/snowy.gif"));
            }else if(weatherCondition.contains("Sunny")) {
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/sunny.gif"));
            }else if(weatherCondition.contains("overcast")) {
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/overcast.gif"));
            }else if(weatherCondition.contains("wind")) {
                weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/windy.gif"));
            }else{weatherIcon.setImage(new Image("file:src/main/resources/weatherIcons/forecast.gif"));}

        } catch (InterruptedException e) {
            System.err.println("Error");
        }
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/calendarWindow.fxml"));
        Node page2 = null;
        try {
            page2 = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        view.setCenter(page2);

        try {
            readCity();
            displayCityData();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}