package org.example.cafeyoficio.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionBD {

    // este main solo para verificar si la conexion con JDBC se logra antes de crear el DAO

    public static void main (String [] args){
        try (Connection conexion = ConexionBD.obtenerConexion()){
            System.out.println("Conexion establecida");

        } catch (SQLException e){
            System.out.println("Error al conectarse con BD "+e.getMessage() );
        }
    }
}
