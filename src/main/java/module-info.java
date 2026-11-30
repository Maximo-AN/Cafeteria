module com.max.cafeteria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.cafeteria.app to javafx.fxml;
    opens com.cafeteria.controlador to javafx.fxml, javafx.base;
    opens com.cafeteria.modelo to javafx.base;

    exports com.cafeteria.app;
}