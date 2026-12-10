package org.example.cafeyoficio.dao;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.conexion.ConexionBD;
import org.example.cafeyoficio.modelo.Visitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class visitanteDAOimpl implements VisitanteDao {


    @Override
    public List<Visitante> obtenerTodos() throws PersistenciaException {

        // realizar la consulta
        String sql = "SELECT rut, nombre_completo, telefono" +
                " FROM visitante ORDER BY nombre_completo";

        // crear la lista
        List<Visitante> visitantes = new ArrayList<>();

        // Abrir conexion
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // recorrer cada registro:
            //rut              VARCHAR(12)   NOT NULL,
            //nombre_completo  VARCHAR(120)  NOT NULL,
            //telefono         VARCHAR(9)    NOT NULL,
            while (rs.next()) {
                Visitante visitante = new Visitante(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"));

                visitantes.add(visitante);
            }
            return visitantes;


        } catch (SQLException e) {
            throw new PersistenciaException("Error a obtener visitantes: " + e.getMessage());
        }

    }

    @Override
    public void insertar(Visitante visitante) throws PersistenciaException {
        // realizar la consulta
        String sql = "INSERT INTO visitante (rut, nombre_completo, telefono) " +
                "VALUES (?, ?, ?)";

        // realizar conexion
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            // remplazar ? por el orden de los datos
            ps.setString(1, visitante.getRut());
            ps.setString(2, visitante.getNombreCompleto());
            ps.setString(3, visitante.getTelefono());

            // insert a la bd
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se inserto el visitante");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error a insertar visitantes: " + e.getMessage());
        }
    }
}