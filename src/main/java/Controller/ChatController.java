package Controller;

import Backend.DB_Connection;
import javafx.fxml.Initializable;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ChatController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

            DB_Connection db = new DB_Connection();
            db.conn("martin_db","martin","martin#432");

    }

}
