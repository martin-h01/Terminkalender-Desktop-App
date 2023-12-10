package terminkalender;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

public class WeatherChange extends PrimaryController{
        @FXML
        TextField cityTextField;
        Key key = new Key();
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

                String cleanedResponse = response.body().toString().replaceAll("[{}\\\",:/]", " " );

                if(cleanedResponse.contains("error")){
                    cleanedResponse = "City not found, please make sure you have not mistyped";
                    System.err.println(cleanedResponse);
                    return;
                }
                //System.out.println(cleanedResponse);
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
            }
            }catch (InterruptedException e) {
                System.err.println("Error");
            }

            try
            {
                String filename= "src/main/java/com/example/demo/weatherlog.txt";
                FileWriter fw = new FileWriter(filename,true); //the true will append the new data
                fw.write(city + "\n");//appends the string to the file
                fw.close();
            }
            catch(IOException ioe)
            {
                System.err.println("IOException: " + ioe.getMessage());
            }
        }

    public void showcity(String city){






            /*if (){
            * show background color
            * icon on schnee regen sonne etc
            * grad celcius
            * region
            * unten rechts synchronisieren
            * unten links stadt ändern
            * */
    }
}
