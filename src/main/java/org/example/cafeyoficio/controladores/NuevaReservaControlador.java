package org.example.cafeyoficio.controladores;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.util.StringConverter;
import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.dao.ReservaDao;
import org.example.cafeyoficio.dao.VisitanteDao;
import org.example.cafeyoficio.modelo.MesaCafe;
import org.example.cafeyoficio.modelo.ReservaServicio;
import org.example.cafeyoficio.modelo.TallerCreativo;
import org.example.cafeyoficio.modelo.Visitante;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class NuevaReservaControlador {

    private ReservaDao daoReserva = null;
    private VisitanteDao daoVisitante = null;

    @FXML
    private ComboBox<String>  cmbFranjaHoraria,
            cmbSector, cmbTematica, cmbTipoReserva;

    @FXML
    private ComboBox<Visitante> cmbVisitante;

    @FXML
    private Spinner<Integer> spnBloquesDuracion,
            spnCantAcompanantes,
            spnCantDegustacion,
            spnCantMateriales;

    @FXML
    private CheckBox chkIncluyeDegustacion;
    @FXML
    private AnchorPane apMesaCafe, apTallerCreativo;

    @FXML
    private Label lblCostoAprox;

    @FXML
    private Button btnRegistrar, btnLimpiar;

    @FXML
    private void initialize() {

        configurarComboBox();
        configurarComboVisitante();
        configurarSpinners();
        configurarPaneles();
        configurarEventosCosto();
        cargarVisitantes();

        btnLimpiar.setOnAction(evento -> limpiarFormulario());
        btnRegistrar.setOnAction(evento -> registrarReserva());
    }


    // CONFIGURACIÓN DE COMBOBOX
    private void configurarComboBox() {

        cmbTipoReserva.getItems().addAll("Mesa de café",
                "Taller creativo"
        );
        cmbFranjaHoraria.getItems().addAll("Mañana", "Tarde", "Noche");
        cmbSector.getItems().addAll("ventanales", "barra", "salon");
        cmbTematica.getItems().addAll("ceramica", "reposteria", "ilustracion");
    }


    // CONFIGURACIÓN DE SPINNERS
    private void configurarSpinners() {

        spnBloquesDuracion.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 1));

        spnCantAcompanantes.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 4, 1));

        spnCantDegustacion.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));

        spnCantMateriales.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 4, 1));

        spnCantDegustacion.setDisable(true);
        spnCantAcompanantes.valueProperty().addListener((obs, anterior, actual) -> ajustarLimiteDegustacion()
        );
        chkIncluyeDegustacion.selectedProperty().addListener((obs, anterior, actual) -> actualizarDegustacion(actual)
        );
        ajustarLimiteDegustacion();
    }


    // VISIBILIDAD DE LOS PANELES
    private void configurarPaneles() {

        apMesaCafe.setVisible(false);
        apMesaCafe.setManaged(false);
        apTallerCreativo.setVisible(false);
        apTallerCreativo.setManaged(false);

        cmbTipoReserva.setOnAction(
                evento -> actualizarPaneles()
        );
    }


    // CAMBIAR PANEL SEGÚN EL TIPO DE RESERVA
    private void actualizarPaneles() {

        String tipo = cmbTipoReserva.getValue();

        boolean esMesa = "Mesa de café".equals(tipo);
        boolean esTaller = "Taller creativo".equals(tipo);

        apMesaCafe.setVisible(esMesa);
        apMesaCafe.setManaged(esMesa);

        apTallerCreativo.setVisible(esTaller);
        apTallerCreativo.setManaged(esTaller);

        actualizarCosto();
    }


    // CONTROLAR DEGUSTACIÓN
    private void actualizarDegustacion(boolean incluye) {

        spnCantDegustacion.setDisable(!incluye);
        if (incluye) {
            spnCantDegustacion.getValueFactory().setValue(1);

        } else {
            spnCantDegustacion.getValueFactory().setValue(0);
        }

    }

    private void ajustarLimiteDegustacion() {
        int maximo = spnCantAcompanantes.getValue() + 1;
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                (SpinnerValueFactory.IntegerSpinnerValueFactory)
                        spnCantDegustacion.getValueFactory();
        factory.setMax(maximo);
        if (factory.getValue() > maximo) {
            factory.setValue(maximo);
        }
    }

    private void registrarReserva() {

        Visitante visitante = cmbVisitante.getValue();
        String tipo = cmbTipoReserva.getValue();
        String franja = cmbFranjaHoraria.getValue();

        // VALIDAR CAMPOS GENERALES
        if (visitante == null || tipo == null || franja == null) {
            mostrarMensaje("Completa los datos generales de la reserva.");
            return;
        }
        // COMPROBAR DAO
        if (daoReserva == null) {
            mostrarMensaje("El DAO de reservas todavía no está inicializado.");
            return;
        }
        try {
            // VALIDAR LÍMITE DE RESERVAS POR VISITANTE
            List<ReservaServicio> reservasVisitante =
                    daoReserva.obtenerPorVisitante(visitante.getRut());

            if (reservasVisitante.size() >= 3) {
                mostrarMensaje("El visitante ya alcanzó el máximo de 3 reservas.");
                return;
            }
            // IDENTIFICAR TIPO DE SERVICIO
            String tipoDAO;
            int maximoReservas;
            if (tipo.equals("Mesa de café")) {
                tipoDAO = "MESA_CAFE";
                maximoReservas = 15;
            } else {
                tipoDAO = "TALLER_CREATIVO";
                maximoReservas = 10;
            }
            // VALIDAR CAPACIDAD DEL SERVICIO
            int reservasActivas =
                    daoReserva.contarReservasActivasPorTipo(tipoDAO);
            if (reservasActivas >= maximoReservas) {
                mostrarMensaje("No existe disponibilidad para este servicio.");
                return;
            }
            // GENERAR CÓDIGO DE RESERVA
            String codigo = daoReserva.generarCodigoReserva();
            ReservaServicio reserva;

            // CONSTRUIR RESERVA DE MESA
            if (tipo.equals("Mesa de café")) {

                String sector = cmbSector.getValue();
                if (sector == null) {
                    mostrarMensaje("Selecciona un sector.");
                    return;
                }
                boolean incluyeDegustacion =
                        chkIncluyeDegustacion.isSelected();
                int personasDegustacion = incluyeDegustacion
                        ? spnCantDegustacion.getValue()
                        : 0;
                reserva = new MesaCafe(codigo, franja, spnBloquesDuracion.getValue(), spnCantAcompanantes.getValue(),
                        sector, incluyeDegustacion, personasDegustacion, visitante
                );
            } else {
                String tematica = cmbTematica.getValue();
                if (tematica == null) {
                    mostrarMensaje("Selecciona una temática.");
                    return;
                }
                reserva = new TallerCreativo(codigo, franja, spnBloquesDuracion.getValue(),
                        spnCantAcompanantes.getValue(), tematica, spnCantMateriales.getValue(), visitante
                );
            }

            // VALIDAR CONDICIONES DEL MODELO
            reserva.validarCondiciones();
            // INSERTAR EN BASE DE DATOS
            daoReserva.insertar(reserva);
            // CONFIRMAR REGISTRO
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Reserva registrada");
            alerta.setHeaderText("¡Reserva creada correctamente!");
            alerta.setContentText(
                    "Código: " + codigo +
                            "\nVisitante: " + visitante.getNombreCompleto() +
                            "\nCosto estimado: $" +
                            String.format("%.0f", reserva.calcularCosto())
            );

            alerta.showAndWait();

            limpiarFormulario();

        } catch (IllegalArgumentException e) {

            mostrarMensaje(e.getMessage());

        } catch (PersistenciaException e) {

            mostrarMensaje("Error al registrar la reserva: " + e.getMessage());
        }
    }


    private void actualizarCosto() {

        String tipo = cmbTipoReserva.getValue();
        Visitante visitante = cmbVisitante.getValue();
        String franja = cmbFranjaHoraria.getValue();

        // Comprobar información general
        if (tipo == null || visitante == null || franja == null) {
            lblCostoAprox.setText("Costo aproximado: --");
            return;
        }

        int bloques = spnBloquesDuracion.getValue();
        int acompanantes = spnCantAcompanantes.getValue();

        try {
            ReservaServicio reserva;
            // RESERVA DE MESA
            if (tipo.equals("Mesa de café")) {
                String sector = cmbSector.getValue();
                if (sector == null) {
                    lblCostoAprox.setText("Costo aproximado: --");
                    return;
                }
                boolean degustacion = chkIncluyeDegustacion.isSelected();
                int personasDegustacion = degustacion
                        ? spnCantDegustacion.getValue()
                        : 0;
                //(String codigoReserva, String franjaHoraria, int duracionBloques, int cantidadAcompanantes,
                // String sector, Boolean incluyeDegustacion, int cantidadPersonasDegustacion, Visitante visitante)
                reserva = new MesaCafe(
                        "TC-0000", franja, bloques, acompanantes,
                        sector, degustacion, personasDegustacion, visitante
                );

                // RESERVA DE TALLER
            } else if (tipo.equals("Taller creativo")) {

                String tematica = cmbTematica.getValue();

                if (tematica == null) {
                    lblCostoAprox.setText("Costo aproximado: --");
                    return;
                }

                reserva = new TallerCreativo("TC-0000", franja, bloques, acompanantes,
                        tematica, spnCantMateriales.getValue(), visitante);

            } else {
                return;
            }

            // OBTENER COSTO DESDE EL MODELO
            double costo = reserva.calcularCosto();
            NumberFormat formato =
                    NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
            lblCostoAprox.setText(
                    "Costo aproximado: $" + formato.format(costo)
            );
        } catch (IllegalArgumentException e) {

            lblCostoAprox.setText("Costo aproximado: --");
        }
    }


    // LIMPIAR FORMULARIO
    private void limpiarFormulario() {

        cmbVisitanteLimpiar();

        cmbTipoReserva.getSelectionModel().clearSelection();
        cmbFranjaHoraria.getSelectionModel().clearSelection();

        cmbSector.getSelectionModel().clearSelection();
        cmbTematica.getSelectionModel().clearSelection();

        spnBloquesDuracion.getValueFactory().setValue(1);
        spnCantAcompanantes.getValueFactory().setValue(1);
        spnCantDegustacion.getValueFactory().setValue(0);
        spnCantMateriales.getValueFactory().setValue(1);

        chkIncluyeDegustacion.setSelected(false);

        actualizarPaneles();
        actualizarCosto();
    }

    private void configurarComboVisitante() {
        cmbVisitante.setEditable(false);
        cmbVisitante.setConverter(new StringConverter<Visitante>() {

            @Override
            public String toString(Visitante visitante) {

                if (visitante == null) {
                    return "";
                }
                return visitante.getRut();
            }
            @Override
            public Visitante fromString(String rut) {
                return null;
            }
        });
    }

    private void cargarVisitantes() {
        if (daoVisitante == null) {
            cmbVisitante.getItems().clear();
            return;
        }
        try {
            ObservableList<Visitante> listaVisitantes =
                    FXCollections.observableArrayList(
                            daoVisitante.obtenerTodos()
                    );

            cmbVisitante.setItems(listaVisitantes);
            if (listaVisitantes.isEmpty()) {
                cmbVisitante.setPromptText("No hay visitantes registrados");
            } else {
                cmbVisitante.setPromptText("Selecciona un visitante");
            }
        } catch (PersistenciaException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de persistencia");
            alerta.setHeaderText("No se pudieron cargar los visitantes");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }


    private void cmbVisitanteLimpiar() {
        // La selección del visitante se conectará
        // cuando incorporemos VisitanteDao.
    }

    private void configurarEventosCosto() {

        // Datos generales
        cmbVisitante.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        cmbFranjaHoraria.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        spnBloquesDuracion.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        spnCantAcompanantes.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        // Mesa de café
        cmbSector.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        spnCantDegustacion.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        // Taller creativo
        cmbTematica.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        spnCantMateriales.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
        chkIncluyeDegustacion.selectedProperty().addListener(
                (obs, anterior, actual) -> actualizarCosto()
        );
    }

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);

        alerta.setTitle("Café y Oficio");
        alerta.setHeaderText("Información de la reserva");
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

}
