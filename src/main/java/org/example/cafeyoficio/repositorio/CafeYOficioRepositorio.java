package org.example.cafeyoficio.repositorio;

import org.example.cafeyoficio.bbdd.PersistenciaException;
import org.example.cafeyoficio.dao.ReservaDao;
import org.example.cafeyoficio.dao.VisitanteDao;
import org.example.cafeyoficio.dao.reservaDAOimpl;
import org.example.cafeyoficio.dao.visitanteDAOimpl;
import org.example.cafeyoficio.modelo.EstadoReserva;
import org.example.cafeyoficio.modelo.ReservaServicio;
import org.example.cafeyoficio.modelo.Visitante;

import java.util.ArrayList;
import java.util.List;

public class CafeYOficioRepositorio {

    // centralizar el acceso a bd

    private final VisitanteDao visitanteDao;
    private ReservaDao reservaDao;

    public CafeYOficioRepositorio(){
        this.visitanteDao = new visitanteDAOimpl();
        this.reservaDao = new reservaDAOimpl();
    }

    // visitantes

    public List<Visitante> listaVisitante()throws PersistenciaException{
        return visitanteDao.obtenerTodos();
    }

    public void registrarVisitante(Visitante visitante)throws PersistenciaException{
        visitanteDao.insertar(visitante);
    }

    // reserva

    public List<ReservaServicio> obtenerReservasPorVisitante(String rut) throws PersistenciaException {
        return reservaDao.obtenerPorVisitante(rut);
    }

    // sobrecarga: filtrar por si se necesita
    public List<ReservaServicio> obtenerReservasPorVisitante(String rut, EstadoReserva estado)throws PersistenciaException{
        List<ReservaServicio> todas = reservaDao.obtenerPorVisitante(rut);
        List<ReservaServicio> filtradas = new java.util.ArrayList<>();

        for (ReservaServicio servicio : todas) {
            if(servicio.getEstado() == estado)
                filtradas.add(servicio);
        }
        return filtradas;
    }

    public int contarReservasPorVisitante(String tipoDAO)throws PersistenciaException{
        return reservaDao.contarReservasActivasPorTipo(tipoDAO);
    }

    public String generarCodigoReserva()throws PersistenciaException{
        return reservaDao.generarCodigoReserva();
    }

    public void registrarReserva (ReservaServicio reserva)throws PersistenciaException{
        reservaDao.insertar(reserva);
    }

    public void actualizarReserva (ReservaServicio reserva)throws PersistenciaException{
        reservaDao.actualizar(reserva);
    }

    public void eliminarReserva (String codigoReserva)throws PersistenciaException{
        reservaDao.eliminar(codigoReserva);
    }

}
