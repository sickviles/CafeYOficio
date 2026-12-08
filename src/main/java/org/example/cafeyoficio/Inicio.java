package org.example.cafeyoficio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Inicio extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(
                Inicio.class.getResource(
                        "/org/example/cafeyoficio/MenuPrincipal.fxml"));

        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("Café y Oficio");
        stage.setScene(scene);
        stage.show();
    }
}