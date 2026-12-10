package org.example.cafeyoficio.controladores;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.dao.ReservaDao;
import org.example.cafeyoficio.dao.VisitanteDao;
import org.example.cafeyoficio.dao.reservaDAOimpl;
import org.example.cafeyoficio.dao.visitanteDAOimpl;
import org.example.cafeyoficio.modelo.Visitante;
import org.example.cafeyoficio.modelo.ReservaServicio;
import org.example.cafeyoficio.modelo.MesaCafe;
import org.example.cafeyoficio.modelo.TallerCreativo;
import org.example.cafeyoficio.repositorio.CafeYOficioRepositorio;

import java.util.List;


public class RegistrarVisitanteControlador {

    //AQUI TIENES QUE INICIALIZAR EL DAO DEL VISITANTE ANTES DE PODER REALIZAR LAS VALIDACIONES
    // nota romi: llamo a repositorio

    private final CafeYOficioRepositorio repositorio = new CafeYOficioRepositorio();

    //CONECION ENTRE EL XFML Y EL CONTROLLER
    @FXML
    private TextField txtNombreApellido, txtRut, txtTelefono;
    @FXML
    private Button btnRegistrar, btnLimpiar, btnVerReservas;
    @FXML
    private Label lblMensaje;
    @FXML
    private TableView<Visitante> tblVisitantes;
    @FXML
    private TableColumn<Visitante,String> colNombreApellido, colRut, colTelefono;


    public void initialize(){
        // Conecto cada columna de la tabla con el atributo de Visitante (llama solo a los getters, ej: getRut)
        colNombreApellido.setCellValueFactory(
                new PropertyValueFactory<>("nombreCompleto")
        );

        colRut.setCellValueFactory(
                new PropertyValueFactory<>("rut")
        );

        colTelefono.setCellValueFactory(
                new PropertyValueFactory<>("telefono")
        );

        btnRegistrar.setOnAction(evento -> {guardarVisitante();});
        btnLimpiar.setOnAction(event -> {limpiar();});
        btnVerReservas.setOnAction(evento -> {verReservas();});
        listarVisitantes();

        tblVisitantes.getSelectionModel().selectedItemProperty().addListener(
                // Detecta cuando hago clic en una fila de la tabla y carga los datos de ese visitante en los campos
                (obs, anterior, actual) -> {
                    if (actual != null) {
                        mostrarEnFormulario(actual);
                    }
                }
        );
    }


    private void guardarVisitante() {

        // Tomar los textos del TextField
        String nombreApellido = txtNombreApellido.getText();
        String rut = txtRut.getText();
        String telefono = txtTelefono.getText();

        // Validar que no esten vacios
        if (nombreApellido.trim().isEmpty() || rut.trim().isEmpty() || telefono.trim().isEmpty()) {
            mostrarError("rellena todos los campos");
            return;
        }
        try  {
            Visitante visitante = new Visitante(rut, nombreApellido , telefono);
            repositorio.registrarVisitante(visitante);
            mostrarExito("Visitante guardado");
            limpiar();
            listarVisitantes();



        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }



    private void listarVisitantes(){
        if (repositorio == null) {
            tblVisitantes.getItems().clear();
            return;
        }
        try {
            ObservableList<Visitante> lista = FXCollections.observableArrayList(repositorio.listaVisitante());
            tblVisitantes.setItems(lista);
        } catch (PersistenciaException e) {
            tblVisitantes.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }

    private void limpiar(){
        txtNombreApellido.setText("");
        txtRut.setText("");
        txtTelefono.setText("");
    }


    private void mostrarEnFormulario(Visitante visitante) {

        txtNombreApellido.setText(visitante.getNombreCompleto());
        txtRut.setText(visitante.getRut());
        txtTelefono.setText(visitante.getTelefono());

    }

    private void verReservas() {

        // Obtener visitante seleccionado
        Visitante visitante = tblVisitantes.getSelectionModel().getSelectedItem();

        if (visitante == null) {
            mostrarInfo("Selecciona un visitante de la tabla.");
            return;
        }

        // Comprobar inicialización del DAO
        if (repositorio == null) {
            mostrarInfo("El DAO de reservas todavía no está inicializado.");
            return;
        }

        try {

            // Consultar reservas asociadas al RUT
            List<ReservaServicio> reservas =
                    repositorio.obtenerReservasPorVisitante(visitante.getRut());
            if (reservas.isEmpty()) {
                mostrarInfo("Este visitante no tiene reservas registradas.");
                return;
            }

            // Construir información de las reservas
            StringBuilder mensaje = new StringBuilder();

            for (ReservaServicio reserva : reservas) {

                String tipoServicio;

                if (reserva instanceof MesaCafe) {
                    tipoServicio = "Mesa de café";
                } else if (reserva instanceof TallerCreativo) {
                    tipoServicio = "Taller creativo";
                } else {
                    tipoServicio = "Servicio";
                }
                mensaje.append("Código: ")
                        .append(reserva.getCodigoReserva()).append("\n");
                mensaje.append("Servicio: ")
                        .append(tipoServicio).append("\n");
                mensaje.append("Estado: ")
                        .append(reserva.getEstado()).append("\n");
                mensaje.append("Duración: ")
                        .append(reserva.getDuracionBloques())
                        .append(" bloques\n");
                mensaje.append("Costo estimado: $")
                        .append(String.format("%.0f", reserva.calcularCosto()))
                        .append("\n");
                mensaje.append("--------------------------------\n");
            }

            // Mostrar ventana con las reservas
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);

            alerta.setTitle("Reservas del visitante");
            alerta.setHeaderText(
                    "Reservas de " + visitante.getNombreCompleto()
            );
            alerta.setContentText(mensaje.toString());
            alerta.showAndWait();
        } catch (PersistenciaException e) {

            mostrarError("Error al consultar las reservas: " + e.getMessage());
        }
    }
}
