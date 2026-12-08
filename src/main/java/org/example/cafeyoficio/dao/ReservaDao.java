package org.example.cafeyoficio.dao;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.modelo.ReservaServicio;

import java.util.List;

public class ReservaDao {

    //AQUI DEBE DE IR UNA SOLICITUD QUE PIDA LAS RESERVAS ASOSCIADAS A CADA VISITANTE.
    public List<ReservaServicio> obtenerPorVisitante(String rut) throws PersistenciaException {
        return null;
        //AL PRINCIPIO TIENES QUE CREAR UNA LISTA PARA DSP SEA RETORNADA.

        //UN EJEMPLO DE QUERY
        /**
         * SELECT *
         * FROM T_RESERVA
         * WHERE FK_RUT_VISITANTE = ?;
         */
        //AL FINAL DE ESTE METODO DEBE RETORNAR UNA LISTA CON LOS DATOS QUE ESTAN EN EL METODO DONDE SE CITA
    }
}
