package Interface;

import java.sql.SQLException;

public interface ChatInterface {

    void insertMessage(String message) throws SQLException;
    String getTableContent() throws SQLException;
}
