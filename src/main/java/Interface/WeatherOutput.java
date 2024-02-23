package Interface;

import java.io.IOException;

public interface WeatherOutput {
    void readCity() throws IOException;
    void displayCityData() throws IOException;

}
