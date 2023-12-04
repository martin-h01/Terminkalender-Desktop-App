package terminkalender;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;

public class WeatherChange {

        @FXML
        TextField txtfield1;
        @FXML
        TextField txtfield2;
        @FXML
        Button searchcity;

        Key key = new Key();

        //protected String city;
        public void findcity(ActionEvent event) throws IOException {

            String city = txtfield1.getText();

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
                System.out.println(cleanedResponse);

                //int last = cleanedResponse.indexOf("gust_kph") + 7;
                //System.out.println(last);

                String[] cityInfoArray = cleanedResponse.split("\\s+");
                System.out.println(Arrays.toString(cityInfoArray));

                String country;
                String region;
                String temp;

                for (int i = 0; i < cityInfoArray.length - 1; i++) {
                    if (cityInfoArray[i].equals("region")) {
                        region = cityInfoArray[i + 1];
                        txtfield2.appendText(region + "\n");
                    }
                    if (cityInfoArray[i].equals("country")) {
                        country = cityInfoArray[i + 1];
                        txtfield2.appendText(country + "\n");
                    }
                    if (cityInfoArray[i].equals("temp_c")) {
                        temp = cityInfoArray[i + 1];
                        txtfield2.appendText(temp + "\n");
                        break;
                    }
                }
            }catch (InterruptedException e) {
                System.err.println("Error");
            }

            try
            {
                String filename= "src/main/java/com/example/demo/wetter.txt";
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
