package terminkalender;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ResourceBundle;

public class WeatherChange implements Initializable {

    @FXML TextField cityTextField;

    ObjectMapper jsonMapper = new ObjectMapper();
    Key key = new Key();

    @FXML Text txtcountry, txttemp, txtregion;
    @FXML Label time;
    @FXML protected ImageView weatherIcon;
    protected String weatherCondition;

    private Logger log = LogManager.getLogger(WeatherChange.class);
    public void citySubmit(ActionEvent event) throws IOException {

        String city = cityTextField.getText();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://weatherapi-com.p.rapidapi.com/current.json?q=" + city))
                    .header("X-RapidAPI-Key", key.key)
                    .header("X-RapidAPI-Host", "weatherapi-com.p.rapidapi.com")
                    .method("GET", HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

            String cleanedResponse = response.body(); //String cleanedResponse = response.body().toString().replaceAll("[{}\\\",:/]", " " );

            if(cleanedResponse.contains("error")){
                cleanedResponse = "City not found, please make sure you have not mistyped";
                log.info(cleanedResponse);
                System.err.println(cleanedResponse);
                return;
            }
            var jsonresp = jsonMapper.readValue(response.body(), JsonObjects.class);
            txtregion.setText(jsonresp.getLocation().getName());
            txtcountry.setText(jsonresp.getLocation().getCountry());
            txttemp.setText(jsonresp.getCurrent().getTempC() + "°C");
            time.setText(jsonresp.getLocation().getLocaltime());

            String weatherCondition = jsonresp.getCurrent().getCondition().getText();
            System.out.println(weatherCondition);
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
            
        }catch (InterruptedException e) {
            System.err.println("Error");
        }
        //neu eingegebene city in log schreiben
        try
        {
            String filename= "src/main/resources/weatherlog/weatherlog.txt";
            FileWriter fw = new FileWriter(filename,true); //the true will append the new data
            fw.write("\n" + city + "\n");//appends the string to the file
            fw.close();
        }
        catch(IOException ioe)
        {
            System.err.println("IOException: " + ioe.getMessage());
        }
    }
    public void cityInfo(Text txtcountry, Text txttemp, Text txtregion, Label time, ImageView weatherIcon, String weatherCondition){
        this.txtcountry = txtcountry;
        this.txttemp = txttemp;
        this.txtregion = txtregion;
        this.time = time;
        this.weatherIcon = weatherIcon;
        this.weatherCondition = weatherCondition;
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
      }
}
