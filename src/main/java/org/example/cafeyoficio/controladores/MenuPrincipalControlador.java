package org.example.cafeyoficio.controladores;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.example.cafeyoficio.Inicio;

import java.io.IOException;

public class MenuPrincipalControlador {

    @FXML
    private Button btnRegistrarVisitante, btnNuevaReserva, btnConsultarReservas;

    public void initialize(){

        // vincular los botones a los eventos
        btnRegistrarVisitante.setOnAction(evento -> { abirRegistrarVisitante(); });
        btnConsultarReservas.setOnAction(evento -> { abirConsultarReservas(); });
        btnNuevaReserva.setOnAction(evento -> { abirNuevaReserva(); });
    }

    private void abirRegistrarVisitante() {
        try {

            // preparar al cargador de interfaces a la ruta exacta
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/cafeyoficio/registrarVisitante.fxml"));
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Nuevo Visitante");
            ventana.setScene(new Scene(root));
            ventana.show();

        } catch (IOException e){
            e.printStackTrace();
        }
    }


    private void abirNuevaReserva() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/cafeyoficio/nuevaReserva.fxml"));
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Nueva Reserva");
            ventana.setScene(new Scene(root));
            ventana.show();

        } catch (IOException e){
            e.printStackTrace();
        }
    }

    private void abirConsultarReservas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/cafeyoficio/consultarReservas.fxml"));
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Consultar Reservas");
            ventana.setScene(new Scene(root));
            ventana.show();

        } catch (IOException e){
            e.printStackTrace();
        }
    }




}
