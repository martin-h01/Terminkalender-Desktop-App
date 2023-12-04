package terminkalender;

import javafx.event.ActionEvent;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
public class WeatherStart {
}/*
    Key key = new Key();
    protected String defaultCity;
    //protected String[] cityarray;
        public void readL() throws IOException {

            List<String> listOfStrings = new ArrayList<String>();
            String filename = "src/main/java/terminkalender/weatherlog.txt";
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line = reader.readLine();

            while (line != null) {
                listOfStrings.add(line);
                line = reader.readLine();
            }

            String[] cityarray = listOfStrings.toArray(new String[0]);

            defaultCity = cityarray[cityarray.length-1];

            String city;

            for (int i = 0; i < cityarray.length - 1; i++) {
                if (cityarray[i].equals("region")) {
                    city = cityarray[i + 1];
                }
            }
        }

    public void findcity(ActionEvent event) throws IOException {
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
            String region;
            String temp;

            for (int i = 0; i < cityInfoArray.length - 1; i++) {
                if (cityInfoArray[i].equals("region")) {
                    region = cityInfoArray[i + 1];
                    txtregion.appendText(region);
                }
                if (cityInfoArray[i].equals("country")) {
                    country = cityInfoArray[i + 1];
                    txtcountry.appendText(country);
                }
                if (cityInfoArray[i].equals("temp_c")) {
                    temp = cityInfoArray[i + 1];
                    txttemp.appendText(temp);
                    break;
                }
            }
        } catch (InterruptedException e) {
            System.err.println("Error");
        }
    }
        public WeatherStart() throws IOException {
        }
}


*/











/*
public class MyClass {

    private String str;

    public void method1() {
        // change str by assigning a new value to it
    }

    public void method2() {
        // the changed value of str is available here
    }
}
*/
