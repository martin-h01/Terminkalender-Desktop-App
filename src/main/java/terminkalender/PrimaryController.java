package terminkalender;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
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
    String defaultCity;
    private Logger log = LogManager.getLogger(PrimaryController.class);

    @FXML
    private Text txtregion;

    @FXML
    private Text txtcountry;

    @FXML
    private Text txttemp;

    @FXML
    private BorderPane view;

  

    @FXML
    public void viewNote(MouseEvent mouseEvent) {
        log.info("Notiz fenster aufgerufen!");

        try {
            // Laden Sie die page2.fxml-Datei
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/noteWindow.fxml"));
            Node page2 = loader.load();

            // Setzen Sie den eigenen Controller für die page2.fxml, wenn notwendig
            // Page2Controller page2Controller = loader.getController();
            // page2Controller.initialize(); // Rufen Sie eine Initialisierungsmethode auf, wenn vorhanden

            // Setzen Sie die geladene Node zur Mitte der BorderPane
            view.setCenter(page2);


        } catch (IOException e) {
            e.printStackTrace();
            // Behandeln Sie die IOException entsprechend
        }
    }

    public void openCalendar(MouseEvent mouseEvent) {

        try {
            // Laden Sie die page2.fxml-Datei
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/calendarWindow.fxml"));
            Node page2 = loader.load();

            // Setzen Sie den eigenen Controller für die page2.fxml, wenn notwendig
            // Page2Controller page2Controller = loader.getController();
            // page2Controller.initialize(); // Rufen Sie eine Initialisierungsmethode auf, wenn vorhanden

            // Setzen Sie die geladene Node zur Mitte der BorderPane
            view.setCenter(page2);

        } catch (IOException e) {
            e.printStackTrace();
            // Behandeln Sie die IOException entsprechend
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

            for (int i = 0; i < cityInfoArray.length - 1; i++) {
                if (cityInfoArray[i].equals("name")) {
                    cityname = cityInfoArray[i + 1];
                    System.out.println(cityname);
                    txtregion.setText(cityname);
                }
                if (cityInfoArray[i].equals("country")) {
                    country = cityInfoArray[i + 1];
                    txtcountry.setText(country);
                }
                if (cityInfoArray[i].equals("temp_c")) {
                    temp = cityInfoArray[i + 1];
                    txttemp.setText(temp);
                    break;
                }
            }
        } catch (InterruptedException e) {
            System.err.println("Error");
        }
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