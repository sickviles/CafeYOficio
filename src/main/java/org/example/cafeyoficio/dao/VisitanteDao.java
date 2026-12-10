package org.example.cafeyoficio.dao;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.modelo.ReservaServicio;
import org.example.cafeyoficio.modelo.Visitante;

import java.util.List;

// tengo que hacerla interface para hacer las implementaciones
public interface VisitanteDao{


    //Metodo del dao para obtener los datos, aqui hace falta una solicitud sql para mandarlo a la tabla de visitantes ingresados
    //Quary con select

    public List<Visitante> obtenerTodos() throws PersistenciaException;

    //Metodo para ingresar un visitante en la vase de datos. aqui manejas directamente con la clase con los metos getters
    public void insertar(Visitante visitante) throws  PersistenciaException;


}
