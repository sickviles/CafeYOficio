package org.example.cafeyoficio.controladores;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.dao.ReservaDao;
import org.example.cafeyoficio.dao.VisitanteDao;
import org.example.cafeyoficio.dao.reservaDAOimpl;
import org.example.cafeyoficio.dao.visitanteDAOimpl;
import org.example.cafeyoficio.modelo.*;
import javafx.scene.control.Alert;
import org.example.cafeyoficio.repositorio.CafeYOficioRepositorio;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ConsultarReservasControlador {
    // declarar los daos SIRVEN PARA LEER VISITANTE Y RESERVAS DESDE EL SQL
    // nota: llamar al repositorio
    private final CafeYOficioRepositorio repositorio = new CafeYOficioRepositorio();

    // para que no me erroge error formatearPesos
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // guardar todas las reservas
    private ObservableList<ReservaServicio> todasReservas = FXCollections.observableArrayList();


    // control de busqueda
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    // tabla principal
    @FXML private TableView<ReservaServicio> tablaReservas;
    @FXML private TableColumn<ReservaServicio, String> colCodigo;
    @FXML private TableColumn<ReservaServicio, String> colTipo;
    @FXML private TableColumn<ReservaServicio, String> colVisitante;
    @FXML private TableColumn<ReservaServicio, String> colFranja;
    @FXML private TableColumn<ReservaServicio, String> colDetalle;
    @FXML private TableColumn<ReservaServicio, String> colEstado;
    @FXML private TableColumn<ReservaServicio, String> colCosto;

    // texto de resumen
    @FXML private Label lblCantidad;
    @FXML private Label lblTotalCosto;
    @FXML private Button btnVolver;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    // crear lista
    private ObservableList<ReservaServicio> listaReservas = FXCollections.observableArrayList();

    private ReservaServicio seleccionada;
    // inicicializar

    @FXML
    private void initialize() {
        cmbFiltroTipo.getItems().addAll("Todos", "Mesa de café", "Taller creativo");
        cmbFiltroTipo.setValue("Todos");

        configurarColumnas();
        tablaReservas.setPlaceholder(new Label("No hay reservas para mostrar."));

        // Al seleccionar una fila, se guarda en seleccionada
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            seleccionada = actual;
        });

        // Filtrar cuando se escribe en el buscador o se cambia el ComboBox
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarTabla());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> filtrarTabla());

        // configurar botones
        btnVolver.setOnAction(evento -> volver());
        btnAvanzarEstado.setOnAction(evento -> avanzarEstado());
        btnEditar.setOnAction(evento -> editarReserva());
        btnEliminar.setOnAction(evento -> eliminarReserva());

        cargarReservas();
    }
    // sirve para cargar las reservas desde el sql
    private void cargarReservas() {

        //para cuando la llame las cosas no se dupliquen
        todasReservas.clear();

        try {
            // obtener vsisitante
            List<Visitante> visitantes = repositorio.listaVisitante();

            // por cada visitante buscar en bd
            for (Visitante visitante : visitantes) {
                List<ReservaServicio> reservasDelVisitante =
                        repositorio.obtenerReservasPorVisitante(visitante.getRut());

                // asignar por completo y agregarla a la lista general
                for (ReservaServicio reserva : reservasDelVisitante) {
                    reserva.setVisitante(visitante);
                    todasReservas.add(reserva);
                }
            }

            // actualizar
            filtrarTabla();
        }catch (PersistenciaException e){
            mostrarAlerta(Alert.AlertType.ERROR, "Error al obtener todos los reservas: " + e.getMessage());
        }
    }
    private void configurarColumnas() {
        // atributos de reserva servicio

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoReserva"));
        colFranja.setCellValueFactory(franja ->
                new SimpleStringProperty(franja.getValue().getFranjaHoraria()));

        // columnas armadas
        colTipo.setCellValueFactory(tipo ->{
            if(tipo.getValue() instanceof  MesaCafe){
                return new SimpleStringProperty("Mesa de cafe");
            }
            return new SimpleStringProperty("Taller creativo");
        });

        colVisitante.setCellValueFactory(visitante ->{
            // de la clase visitante obtenemos la clase visi
            Visitante visi = visitante.getValue().getVisitante();
            return new SimpleStringProperty(visi.getRut() + " " +
                    visi.getNombreCompleto());
        });

        colDetalle.setCellValueFactory(detalle -> {
            // de la clase reserva obtenemos el obj
            ReservaServicio reserva = detalle.getValue();

            if (reserva instanceof MesaCafe mesaCafe) {
                return new SimpleStringProperty("Sector: " + mesaCafe.getSector());
            } else if (reserva instanceof TallerCreativo tallerCreativo) {
                return new SimpleStringProperty("Tématica: " + tallerCreativo.getTematica());
            }
            return null;
        });

        // obtengo el estado de enum y lo convieto a texto con .name
        colEstado.setCellValueFactory(estado ->{
            return new SimpleStringProperty(estado.getValue().getEstado().name());
        });

        // sacado de la ayudantía:
        // El costo es un cálculo (no un atributo): se muestra con formato $xx.xxx
        // colCosto.setCellValueFactory(c ->
        //      new SimpleStringProperty(formatearPesos(c.getValue().calcularPrecioVenta())));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPesos(c.getValue().calcularCosto()))
        );


    }
    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }
    private void filtrarTabla() {
        // guardo lo que se escribio y escogio
        String textoBuscado = txtBuscar.getText().trim().toLowerCase();
        String tipoElegido = cmbFiltroTipo.getValue();

        // crear lista vacia
        ObservableList<ReservaServicio> listaFiltrada = FXCollections.observableArrayList();
        double totalCosto = 0;

        for (ReservaServicio reserva : todasReservas) {

            // si eligue mesa cafe, pero no es reserva de ahi se salta
            if ("Mesa de café".equals(tipoElegido) && !(reserva instanceof MesaCafe)) {
                continue;
            }
            // si eligue taller creativo, pero no es reserva de ahi se salta
            if ("Taller creativo".equals(tipoElegido) && !(reserva instanceof TallerCreativo)) {
                continue;
            }

            // si no esta ni el codigo ni el rut
            String codigo = reserva.getCodigoReserva().toLowerCase();
            String rut = reserva.getVisitante().getRut().toLowerCase();
            if (!codigo.contains(textoBuscado) && !rut.contains(textoBuscado)) {
                continue;
            }

            // si paso el for entonces sí cumple y entra a la tabla :3
            listaFiltrada.add(reserva);
            totalCosto += reserva.calcularCosto();
        }

        tablaReservas.setItems(listaFiltrada);
        lblCantidad.setText("   Reservas mostradas: " + listaFiltrada.size());
        lblTotalCosto.setText("   Total estimado: " + formatearPesos(totalCosto));
    }

    @FXML
    private void avanzarEstado(){
        ReservaServicio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una reserva de la tabla para avanzar su estado.");
            return;
        }

        // se revisa en que estado está y pasa a la siguiente
        if (seleccionada.getEstado() == EstadoReserva.SOLICITADA){
            seleccionada.setEstado(EstadoReserva.CONFIRMADA);
        } else if (seleccionada.getEstado() == EstadoReserva.CONFIRMADA){
            seleccionada.setEstado(EstadoReserva.EN_CURSO);
        } else if (seleccionada.getEstado() == EstadoReserva.EN_CURSO){
            seleccionada.setEstado(EstadoReserva.COMPLETADA);
        } else {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Esta reserva ya se encuentra COMPLETADA.");
            return;
        }

        // guardar el estado en la base de datos
        try {
            repositorio.actualizarReserva(seleccionada);

            // metodo investigado, sirve para refrescar la pantalla sin necesidad de cerrarla y muestra los datos en la tabla
            tablaReservas.refresh();
        }catch (PersistenciaException e){
            mostrarAlerta(Alert.AlertType.WARNING, "Error al actualizar esta reserva." );
            System.out.println(e.getMessage());
        }



    }
    @FXML
    private void eliminarReserva(){

        ReservaServicio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();

        // si no selecciono nada

        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una reserva de la tabla para eliminar.");
            return;
        }

        // crear cuadros de confirmacion, idea sacada de la ayudantía 3

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminar");
        confirmacion.setHeaderText("¿Desea eliminar la reserva?" + seleccionada.getCodigoReserva());
        confirmacion.setContentText("Visitante: " + seleccionada.getVisitante().getNombreCompleto());

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        // si canceló o cerro ventana no hacer nada
        if (resultado.isEmpty() || resultado.get() != ButtonType.OK) {
            return;
        }

        try {
            // eliminar registro en la bd
            repositorio.eliminarReserva(seleccionada.getCodigoReserva());

            // lista
            todasReservas.remove(seleccionada);

            // refrescar tabla
            filtrarTabla();
        }catch (PersistenciaException e){
            mostrarAlerta(Alert.AlertType.WARNING, "Error al eliminar esta reserva.");
            System.out.println(e.getMessage());
        }


    }

    public void editarReserva(){
        ReservaServicio seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una reserva de la tabla para editar.");
            return;
        }

        try {
            FXMLLoader cargadorFormulario = new FXMLLoader(getClass().getResource("/org/example/cafeyoficio/nuevaReserva.fxml"));

            // Parent root es la variable que guarda toda la pantalla visual armada
            Parent root = cargadorFormulario.load();

            NuevaReservaControlador controlador = cargadorFormulario.getController();
            controlador.cargarReservaParaEditar(seleccionada);

            Stage ventana = new Stage();
            ventana.setTitle("Editar Reserva - " + seleccionada.getCodigoReserva());
            ventana.setScene(new Scene(root));
            ventana.showAndWait();

            filtrarTabla();
            tablaReservas.refresh();

        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir la ventana de edición: " + e.getMessage());
        }
    }

    public void volver() {
        Stage ventana = (Stage) btnVolver.getScene().getWindow();

        //regresar al menú principal
        ventana.close();
    }

    // mostrar mensaje

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Café y Oficio");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


}

