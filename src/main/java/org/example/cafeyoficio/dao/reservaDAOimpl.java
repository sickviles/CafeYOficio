package org.example.cafeyoficio.dao;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.conexion.ConexionBD;
import org.example.cafeyoficio.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class reservaDAOimpl implements ReservaDao{

    // obtener las reservas del visitante segun rut
    @Override
    public List<ReservaServicio> obtenerPorVisitante(String rut) throws PersistenciaException {
        //crear lista
        List<ReservaServicio> listas = new ArrayList<>();

        // realizar consulta
        // selecciona todas las columnas de reserva filtrando solo por rut
        String sql = "SELECT * FROM reserva WHERE rut_visitante = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
        PreparedStatement ps = conexion.prepareStatement(sql)){

            // ereemplazar el signo por el rut recibido
            ps.setString(1, rut);

            // ejecutar la consulta
            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()){

                    // declarar variable para guardar el objeto
                    ReservaServicio reserva;

                    // si es mesa cafe:
                    // public MesaCafe(String codigoReserva, String franjaHoraria, int duracionBloques, int cantidadAcompanantes,
                    //                 String sector, Boolean incluyeDegustacion, int cantidadPersonasDegustacion, Visitante visitante) {
                    //        super(codigoReserva, franjaHoraria, duracionBloques, cantidadAcompanantes, visitante);
                    //        setSector(sector);
                    //        setIncluyeDegustacion(incluyeDegustacion);
                    //        setCantidadPersonasDegustacion(cantidadPersonasDegustacion);
                    //    }
                    if ("MESA_CAFE".equals(rs.getString("tipo_reserva"))){
                        String rutVisitante = rs.getString("rut_visitante");
                        Visitante visitante = new Visitante();
                        visitante.setRut(rutVisitante);

                        reserva = new MesaCafe(
                                rs.getString("codigo_reserva"),
                                rs.getString("franja_horaria"),
                                rs.getInt("duracion_bloques"),
                                rs.getInt("cantidad_acompanantes"),
                                rs.getString("sector"),
                                rs.getBoolean("incluye_degustacion"),
                                rs.getInt("cant_personas_degus"),
                                visitante);
                    }else{
                        // public TallerCreativo(String codigoReserva, String franjaHoraria, int duracionBloques, int cantidadAcompanantes, String tematica, int cantidadKitsMateriales, Visitante visitante) {
                        //        super(codigoReserva, franjaHoraria, duracionBloques, cantidadAcompanantes, visitante);
                        //        setCantidadKitsMateriales(cantidadKitsMateriales);
                        //        setTematica(tematica);
                        //    }
                        String rutVisitante = rs.getString("rut_visitante");
                        Visitante visitante = new Visitante();
                        visitante.setRut(rutVisitante);

                        reserva = new TallerCreativo(
                                rs.getString("codigo_reserva"),
                                rs.getString("franja_horaria"),
                                rs.getInt("duracion_bloques"),
                                rs.getInt("cantidad_acompanantes"),
                                rs.getString("tematica"),
                                rs.getInt("cantidad_kits_materiales"),
                                visitante);

                        }
                    // leer el estado guardado en la bd
                    String estadoTexto = rs.getString("estado"); // se pide el texto a la bd donde esta la columna estado
                    if (estadoTexto != null && !estadoTexto.isBlank()){
                        reserva.setEstado(EstadoReserva.valueOf(estadoTexto));

                        //valueOf(...) transforma un String
                        // en el valor real del enum EstadoReserva.CONFIRMADA
                    }
                    listas.add(reserva);
                }
                return listas;
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al obtener por visitante: " + e.getMessage());
        }

    }

    @Override
    public void insertar(ReservaServicio reserva) throws PersistenciaException {

        // generar las consulta
        String sql = "INSERT INTO reserva (codigo_reserva, rut_visitante, tipo_reserva, franja_horaria, "+
                "duracion_bloques, cantidad_acompanantes, estado, sector, incluye_degustacion, " +
                "cant_personas_degus, tematica, cantidad_kits_materiales)"+
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // Abrir conexion

        try (Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)){

            // cargar datos comunes
            ps.setString(1, reserva.getCodigoReserva());
            ps.setString(2, reserva.getVisitante().getRut());
            // aun no cargo el 3 porque es tipo reserva
            ps.setString(4, reserva.getFranjaHoraria());
            ps.setInt(5, reserva.getDuracionBloques());
            ps.setInt(6, reserva.getCantidadAcompanantes());
            ps.setString(7, reserva.getEstado().name());

            // dependiendo el tipo

            if (reserva instanceof MesaCafe mesaCafe){

                ps.setString(3, "MESA_CAFE");
                ps.setString(8, mesaCafe.getSector());
                ps.setBoolean(9, mesaCafe.isIncluyeDegustacion());
                ps.setInt(10, mesaCafe.getCantidadPersonasDegustacion());

                // atributos que quedan nulos
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.INTEGER);

            } else if (reserva instanceof TallerCreativo tallerCreativo) {
                ps.setString(3, "TALLER_CREATIVO");

                // ATRIBUTOS NULL
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.INTEGER);

                ps.setString(11, tallerCreativo.getTematica());
                ps.setInt(12, tallerCreativo.getCantidadKitsMateriales());

            }

            // ejecutar
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw  new PersistenciaException("La reserva ha sido afectada");
            }
        }catch (SQLException e){
            throw new PersistenciaException("Error al obtener por insertar: " + e.getMessage());
        }

    }

    // cuantas reservas activas hay
    @Override
    public int contarReservasActivasPorTipo(String tipoDAO) throws PersistenciaException {
        int total = 0;

        // SELECT COUNT SIRVE PARA COBTAR CUANTAS FILAS CUMPLEN LA CONDICION
        String sql = "SELECT COUNT(*) FROM reserva WHERE tipo_reserva = ? "+
                "AND estado IN ('SOLICITADA', 'CONFIRMADA', 'EN_CURSO')";

        // ABRIR CONEXION

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)){
            // remplazar el ? por el dato
            ps.setString(1, tipoDAO);

            // ejecutar consulta
            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    total = rs.getInt(1); // leer columna 1
                }
            }

            return total;

        }catch (SQLException e){
            throw new PersistenciaException("Error al obtener por contar reservas: " + e.getMessage());
        }
    }

    @Override
    public String generarCodigoReserva() throws PersistenciaException {

        int siguienteNum = 1;
        String sql = "SELECT MAX(CAST(SUBSTRING(CODIGO_RESERVA, 4) AS UNSIGNED))" +
                " FROM reserva WHERE CODIGO_RESERVA REGEXP '^TC-[0-9]{4}$';";

        // abrir conexion

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            // verificar si existe algun registro, al num max le sumamos uno
            if (rs.next()){
                int ultimoNum = rs.getInt(1);
                siguienteNum = ultimoNum + 1;
            }

            // dar el formato de 4 digitos
            // String.format es para darle formato a un texto combinando palabras fijas con variables
            return String.format("TC-%04d", siguienteNum);


        }catch (SQLException e){
            throw new PersistenciaException("Error al obtener por generar codigo: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(ReservaServicio reserva) throws PersistenciaException {
        //generar la consulta
        String sql = "UPDATE reserva SET " +
                "franja_horaria = ?, " +
                "duracion_bloques = ?, " +
                "cantidad_acompanantes = ?, " +
                "estado = ?, " +
                "sector = ?, " +
                "incluye_degustacion = ?, " +
                "cant_personas_degus = ?, " +
                "tematica = ?, " +
                "cantidad_kits_materiales = ? " +
                "WHERE codigo_reserva = ?";

        // abrir conexion
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)){

            // cargar datos comunes
            ps.setString(1, reserva.getFranjaHoraria());
            ps.setInt(2, reserva.getDuracionBloques());
            ps.setInt(3, reserva.getCantidadAcompanantes());
            ps.setString(4, reserva.getEstado().name());

            // dependiendo el tippo

            if (reserva instanceof MesaCafe mesaCafe){
                ps.setString(5, mesaCafe.getSector());
                ps.setBoolean(6, mesaCafe.isIncluyeDegustacion());
                ps.setInt(7, mesaCafe.getCantidadPersonasDegustacion());

                //NULOS
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
            } else if (reserva instanceof TallerCreativo tallerCreativo) {

                // nulos
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.INTEGER);

                // los de la clase
                ps.setString(8, tallerCreativo.getTematica());
                ps.setInt(9, tallerCreativo.getCantidadKitsMateriales());

            }
            // CODIGO A RESERVA A MOD
            ps.setString(10, reserva.getCodigoReserva());

            // ejecutar
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontro reserva para actualizar");
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al obtener por actualizar reserva: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(String codigoReserva) throws PersistenciaException {

        // hacer la consulta
        String sql = "DELETE FROM reserva WHERE codigo_reserva = ?";

        // ABRIR CONEEXION
        try(Connection conexion = ConexionBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigoReserva);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se encontro reserva para eliminar");
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al eliminar reserva: " + e.getMessage());
        }
    }

    private int obtener_tipo(ReservaServicio reserva){
        if (reserva instanceof MesaCafe){
            return 1;
        }
        return 2;
    }
}
