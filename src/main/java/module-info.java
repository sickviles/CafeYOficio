module org.example.cafeyoficio {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports org.example.cafeyoficio;

    opens org.example.cafeyoficio to javafx.fxml;
    opens org.example.cafeyoficio.controladores to javafx.fxml;
    opens org.example.cafeyoficio.modelo to javafx.base;
}