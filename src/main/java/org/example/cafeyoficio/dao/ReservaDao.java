package org.example.cafeyoficio.dao;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.modelo.ReservaServicio;

import java.util.List;

public interface ReservaDao {

    //AQUI DEBE DE IR UNA SOLICITUD QUE PIDA LAS RESERVAS ASOSCIADAS A CADA VISITANTE.
    public List<ReservaServicio> obtenerPorVisitante(String rut) throws PersistenciaException;

    // NOTA ROMINA: doy por entendido a que se reiere que se obtiene las reservadas a un visitante con el rut

        //AL PRINCIPIO TIENES QUE CREAR UNA LISTA PARA DSP SEA RETORNADA.

        //UN EJEMPLO DE QUERY
        /**
         * SELECT *
         * FROM T_RESERVA
         * WHERE FK_RUT_VISITANTE = ?;
         */
        //AL FINAL DE ESTE METODO DEBE RETORNAR UNA LISTA CON LOS DATOS QUE ESTAN EN EL METODO DONDE SE CITA


    public void insertar(ReservaServicio reserva) throws  PersistenciaException;

    // NOTA ROMINA: doy por entendido que es regisrtrar una reserva con su visitante
        //ESTE METODO DEBE registrar la reserva y su correspondiente relación con el visitante.
        //LA CLASE DE RESERAVA TIENE IMCORPORADO DENTRO DE SUS DATOS UN VISITANTE DE CLASE VISITANTE.
        //ASI QUE DE AHI SE PUEDE MANEJAR DIRECTAMENTE SITANDO SOLO RESERVA


    public int contarReservasActivasPorTipo(String tipoDAO) throws PersistenciaException;

    // NOTA ROMINA: doy por entendido que se trata de reservas activas existen para un tipo de reserva dado
        //Este metodo MANEJAR EL LIMITE PARA CADA TIPO DE RESERVA
        //AQUI UN EJEMPLO:
        /**
         *     SELECT COUNT(*)
         *     FROM T_RESERVA
         *     WHERE TIPO_RESERVA = ?
         *     AND ESTADO IN ('SOLICITADA', 'CONFIRMADA', 'EN_CURSO')
         */

        //ESTE METODO AL FINAL DEBE DE RETORNAR UN NUMERO ENTERO


    public String generarCodigoReserva() throws PersistenciaException;

        //AQUI SE GENERA AUTOMATICAMENTE EL SIGUIENTE NUMERO CON EL FORMATO DE CODIGO
        //ME RECOMENDO USAR ESTE SIGUENTE QUERY PARA PODER DAR FORMATO
        /**
         * SELECT
         *     COALESCE(
         *         MAX(CAST(SUBSTRING(CODIGO_RESERVA, 4) AS UNSIGNED)),
         *         0
         *     ) + 1 AS SIGUIENTE_NUMERO
         * FROM T_RESERVA
         * WHERE CODIGO_RESERVA REGEXP '^TC-[0-9]{4}$';
         */
        // este codigo moldea al siguente numero
        // Si no te quedo claro esto lo estudie y te puedo decir como implementarlo
        // Pero practicamente lo que hace es que lee el codigo de la base de datos: "TC-0002"
        // Y registra al siguente numero con el adicional osea :"TC-0002"
        //String codigo = String.format("TC-%04d", siguienteNumero);
    public void actualizar(ReservaServicio reserva) throws  PersistenciaException;

    public void eliminar(String codigoReserva) throws PersistenciaException;
}
