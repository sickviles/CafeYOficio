package org.example.cafeyoficio.conexion;
 import java.sql.Connection;
 import java.sql.SQLException;
 import java.sql.DriverManager;

public class ConexionBD {

    private  static  String URL = "jdbc:mysql://localhost:3306/cafe_y_oficio";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD(){

    }

    public static Connection obtenerConexion() throws SQLException {
        return  DriverManager.getConnection(URL,USUARIO,CLAVE);
    }

    // cerrar conexion
    public static void cerrarConexion(Connection conexion) throws SQLException{
        if(conexion!=null){
            try{
                if (!conexion.isClosed()){
                    conexion.close();
                }
            }catch(SQLException e){
                System.out.println("error de cerrar la conexion " + e.getMessage());
            }
        }
    }

}
