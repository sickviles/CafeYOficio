package org.example.cafeyoficio.dao;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.conexion.ConexionBD;
import org.example.cafeyoficio.modelo.MesaCafe;
import org.example.cafeyoficio.modelo.ReservaServicio;
import org.example.cafeyoficio.modelo.TallerCreativo;
import org.example.cafeyoficio.modelo.Visitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

                        listas.add(reserva);
                    }
                }
                return listas;
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al obtener por visitante: " + e.getMessage());
        }

    }

    @Override
    public void insertar(ReservaServicio reserva) throws PersistenciaException {

    }

    @Override
    public int contarReservasActivasPorTipo(String tipoDAO) throws PersistenciaException {
        return 0;
    }

    @Override
    public String generarCodigoReserva() throws PersistenciaException {
        return "";
    }

    private int obtener_tipo(ReservaServicio reserva){
        if (reserva instanceof MesaCafe){
            return 1;
        }
        return 2;
    }
}
