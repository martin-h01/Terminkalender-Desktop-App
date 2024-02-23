package Interface;

import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.io.IOException;

public interface WeatherService {

    void citySubmit(ActionEvent event) throws IOException;
    void cityInfo(Text txtcountry, Text txttemp, Text txtregion, Label time, ImageView weatherIcon, String weatherCondition);
}
