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
import org.example.cafeyoficio.dao.reservaDAOimpl;
import org.example.cafeyoficio.dao.visitanteDAOimpl;
import org.example.cafeyoficio.modelo.*;
import org.example.cafeyoficio.repositorio.CafeYOficioRepositorio;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class NuevaReservaControlador {

    private final CafeYOficioRepositorio repositorio= new CafeYOficioRepositorio();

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

        // cargar las opciones fijas del comboBox
        cmbTipoReserva.getItems().addAll("Mesa de café", "Taller creativo");
        cmbFranjaHoraria.getItems().addAll("Mañana", "Tarde", "Noche");
        cmbSector.getItems().addAll("ventanales", "barra", "salon");
        cmbTematica.getItems().addAll("ceramica", "reposteria", "ilustracion");
    }


    // CONFIGURACIÓN DE SPINNERS
    private void configurarSpinners() {

        // poner topes propuestos en la propuesta entregada
        // 1 a 6 bloques, 1 a 4 acompañantes, 0 a 5 personas con degustación, 1 a 4 kits de materiales
        spnBloquesDuracion.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 1));

        spnCantAcompanantes.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 4, 1));

        spnCantDegustacion.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));

        spnCantMateriales.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 4, 1));

        spnCantDegustacion.setDisable(true);

        // sensores que reaccionan sin necesidad de darle click
        spnCantAcompanantes.valueProperty().addListener(
                (obs, anterior, actual) -> ajustarLimiteDegustacion());

        chkIncluyeDegustacion.selectedProperty().addListener(
                (obs, anterior, actual) -> actualizarDegustacion(actual));
        ajustarLimiteDegustacion();
    }


    // VISIBILIDAD DE LOS PANELES: mostrar u ocultar dependiendo el servicio
    private void configurarPaneles() {

        apMesaCafe.setVisible(false);
        // no ocupar espacios invisibles
        apMesaCafe.setManaged(false);
        apTallerCreativo.setVisible(false);
        apTallerCreativo.setManaged(false);

        cmbTipoReserva.setOnAction(
                evento -> actualizarPaneles()
        );
    }


    // CAMBIAR PANEL SEGÚN EL TIPO DE RESERVA: segun lo que escoga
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
        if (repositorio == null) {
            mostrarMensaje("El DAO de reservas todavía no está inicializado.");
            return;
        }

        // si estamos modificando una reserva existente, esto se agregó para que
        // cuando uno edite actualice y no crea una nueva

        if (reservaEnEdicion != null) {
            try{
                String codigoActual = reservaEnEdicion.getCodigoReserva();
                EstadoReserva estadoReserva = reservaEnEdicion.getEstado();
                ReservaServicio reservaActualizada;

                if (reservaEnEdicion instanceof MesaCafe){
                    String sector = cmbSector.getValue();
                    if (sector == null || sector.isEmpty()) {
                        mostrarMensaje("Seleccione una sector de la reserva.");
                        return;
                    }
                    // revisar si el chk esta marcado
                    boolean incluyeDegustacion = chkIncluyeDegustacion.isSelected();

                    // si esta marcado toma el numero, sino guarda 0
                    int personasDegustacion = incluyeDegustacion
                            ? spnCantDegustacion.getValue()
                            : 0;
                    MesaCafe mesa = new MesaCafe(
                            codigoActual, franja, spnBloquesDuracion.getValue(),
                            spnCantAcompanantes.getValue(), sector, incluyeDegustacion,
                            personasDegustacion, visitante
                    );
                    mesa.setEstado(estadoReserva);
                    reservaActualizada = mesa;
                }else {
                    String tematica = cmbTematica.getValue();
                    if (tematica == null || tematica.isEmpty()) {
                        mostrarMensaje("Seleccione una tematica de la reserva.");
                        return;
                    }

                    TallerCreativo taller = new TallerCreativo(
                            codigoActual, franja, spnBloquesDuracion.getValue(),
                            spnCantAcompanantes.getValue(), tematica,
                            spnCantMateriales.getValue(), visitante
                    );
                    taller.setEstado(estadoReserva);
                    reservaActualizada = taller;
                }

                // validar y los cambios en bd
                reservaActualizada.validarCondiciones();
                repositorio.actualizarReserva(reservaActualizada);

                // avisar
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Reserva actualizada");
                alert.setHeaderText("Reserva actualizada");
                alert.setContentText("Reserva" + codigoActual + "actualizada");
                alert.showAndWait();

                limpiarFormulario();
                return;


            }catch (IllegalArgumentException e){
                mostrarMensaje(e.getMessage());
                return;
            }catch (PersistenciaException e){
                mostrarMensaje("error en actualizarr reserva: "+ e.getMessage());
                return;
            }
        }


        try {
            // VALIDAR LÍMITE DE RESERVAS POR VISITANTE
            List<ReservaServicio> reservasVisitante =
                    repositorio.obtenerReservasPorVisitante(visitante.getRut());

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
                    repositorio.contarReservasPorVisitante(tipoDAO);
            if (reservasActivas >= maximoReservas) {
                mostrarMensaje("No existe disponibilidad para este servicio.");
                return;
            }
            // GENERAR CÓDIGO DE RESERVA
            String codigo = repositorio.generarCodigoReserva();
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
            repositorio.registrarReserva(reserva);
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
        // resetear modo edicion
        reservaEnEdicion = null;
        cmbVisitante.setDisable(false);
        cmbTipoReserva.setDisable(false);
        btnRegistrar.setText("Registrar");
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
        if (repositorio == null) {
            cmbVisitante.getItems().clear();
            return;
        }
        try {
            ObservableList<Visitante> listaVisitantes =
                    FXCollections.observableArrayList(
                            repositorio.listaVisitante()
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


    // metodo para poder hacer modificacion

    private ReservaServicio reservaEnEdicion = null;

    public void cargarReservaParaEditar(ReservaServicio reserva) {
        //  guardamos la reserva que nos mandaron desde la tabla para saber cuál modificar al guardar
        this.reservaEnEdicion = reserva;

        // Cambiamos el texto del botón para que el usuario sepa que está guardando una edición
        btnRegistrar.setText("GUARDAR CAMBIOS");

        // rellenamos los campos generales con los datos que ya tenía la reserva para que se pueda visualoizar
        cmbVisitante.setValue(reserva.getVisitante());
        cmbVisitante.setDisable(true); // Bloqueamos el visitante porque una reserva no cambia de dueño
        cmbFranjaHoraria.setValue(reserva.getFranjaHoraria());
        spnBloquesDuracion.getValueFactory().setValue(reserva.getDuracionBloques());
        spnCantAcompanantes.getValueFactory().setValue(reserva.getCantidadAcompanantes());

        // Revisamos si la reserva es MesaCafe o TallerCreativo usando instanceof
        if (reserva instanceof MesaCafe mesa) {
            cmbTipoReserva.setValue("Mesa de café");
            actualizarPaneles();
            cmbSector.setValue(mesa.getSector());
            chkIncluyeDegustacion.setSelected(mesa.isIncluyeDegustacion());
            spnCantDegustacion.getValueFactory().setValue(mesa.getCantidadPersonasDegustacion());

        } else if (reserva instanceof TallerCreativo taller) {
            cmbTipoReserva.setValue("Taller creativo");
            actualizarPaneles();
            cmbTematica.setValue(taller.getTematica());
            spnCantMateriales.getValueFactory().setValue(taller.getCantidadKitsMateriales());
        }

        // Bloqueamos el tipo de reserva para que no transformen una Mesa en Taller al editar
        cmbTipoReserva.setDisable(true);

        // 6. Recalculamos el texto "Costo aproximado: $..." con los datos cargados
        actualizarCosto();

    }

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);

        alerta.setTitle("Café y Oficio");
        alerta.setHeaderText("Información de la reserva");
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

}
