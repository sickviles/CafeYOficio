package org.example.cafeyoficio.modelo;

public class MesaCafe extends ReservaServicio{


    //Cree las validaciones dentro de cada setter de forma individual en el caso se haga un cambio de forma idividual
    //El metodo validar realiza todas las validaciones de una para poder verificar al momento de ingresar la clase

    // atributos
    private String sector;
    private boolean incluyeDegustacion;
    private int cantidadPersonasDegustacion;



    public MesaCafe(String codigoReserva, String franjaHoraria, int duracionBloques, int cantidadAcompanantes,
                    String sector, Boolean incluyeDegustacion, int cantidadPersonasDegustacion, Visitante visitante) {
        super(codigoReserva, franjaHoraria, duracionBloques, cantidadAcompanantes, visitante);
        setSector(sector);
        setIncluyeDegustacion(incluyeDegustacion);
        setCantidadPersonasDegustacion(cantidadPersonasDegustacion);
    }

    //GETTERS
    public String getSector (){ return sector;}

    public boolean isIncluyeDegustacion(){ return incluyeDegustacion;}

    public int getCantidadPersonasDegustacion (){return cantidadPersonasDegustacion;}

    //SETTERS
    public void setSector(String sector){
        if(sector == null || (!sector.equals("ventanales") && !sector.equals("barra") && !sector.equals("salon"))){
            throw new IllegalArgumentException("Los sectores disponibles deben de ser solo ventana, salon o barra");
        }else{
            this.sector = sector;
        }

    }

    public void setIncluyeDegustacion(Boolean incluyeDegustacion){
        this.incluyeDegustacion = incluyeDegustacion;
    }

    public void setCantidadPersonasDegustacion(int cantidadPersonasDegustacion){

        if (cantidadPersonasDegustacion < 0 || cantidadPersonasDegustacion > cantidadAcompanantes + 1){
            throw new IllegalArgumentException
                    ("La cantidad de personas de degustacion debe ser menor a la cantidad de acompañantes");
        }else{
            this.cantidadPersonasDegustacion = cantidadPersonasDegustacion;
        }

    }


    @Override
    public double calcularCosto() {

        return (duracionBloques * 4500) +
                (sector.equals("ventanales") ? 2000 : 0) +
                (3500 * cantidadPersonasDegustacion) ;
    }


    @Override
    public void validarCondiciones() {

        // Validar sector
        if (sector == null ||
                (!sector.equals("ventanales") &&
                        !sector.equals("barra") &&
                        !sector.equals("salon"))) {

            throw new IllegalArgumentException(
                    "El sector seleccionado no es válido."
            );
        }

        // Validar duración
        if (duracionBloques < 1 || duracionBloques > 6) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y 6 bloques."
            );
        }

        // Validar acompañantes
        if (cantidadAcompanantes < 1 || cantidadAcompanantes > 4) {
            throw new IllegalArgumentException(
                    "La cantidad de acompañantes debe estar entre 1 y 4."
            );
        }

        // Validar degustación
        int totalAsistentes = cantidadAcompanantes + 1;

        if (incluyeDegustacion) {

            if (cantidadPersonasDegustacion < 1 ||
                    cantidadPersonasDegustacion > totalAsistentes) {

                throw new IllegalArgumentException(
                        "La cantidad de personas con degustación no es válida."
                );
            }

        } else {

            if (cantidadPersonasDegustacion != 0) {
                throw new IllegalArgumentException(
                        "Si no incluye degustación, la cantidad debe ser 0."
                );
            }
        }
    }

}
