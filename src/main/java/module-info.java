module com.example.terminkalender {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires org.apache.logging.log4j;
    requires java.net.http;
    requires java.desktop;

    opens terminkalender to javafx.fxml;
    exports terminkalender;

}