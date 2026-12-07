module org.example.cafeyoficio {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.cafeyoficio to javafx.fxml;
    exports org.example.cafeyoficio;
}