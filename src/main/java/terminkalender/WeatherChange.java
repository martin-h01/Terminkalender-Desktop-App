package terminkalender;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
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

public class WeatherChange extends PrimaryController implements Initializable {
    @FXML TextField cityTextField;

    protected Stage stage;
    protected Scene scene;
    Key key = new Key();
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
        }catch (InterruptedException e) {
            System.err.println("Error");
        }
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
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/restartWindow.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.setX(700);
        stage.setY(300);
        //stage.centerOnScreen();
        stage.show();
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}
