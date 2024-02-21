package Interface;

import java.io.IOException;

public interface WeatherService {
    void readCity() throws IOException;
    void displayCityData() throws IOException;

}
