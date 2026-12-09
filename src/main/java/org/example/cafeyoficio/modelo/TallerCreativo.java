package org.example.cafeyoficio.modelo;

public class TallerCreativo extends ReservaServicio{

    // atributos
    private String tematica;
    private int cantidadKitsMateriales;

    public TallerCreativo(String codigoReserva, String franjaHoraria, int duracionBloques, int cantidadAcompanantes, String tematica, int cantidadKitsMateriales, Visitante visitante) {
        super(codigoReserva, franjaHoraria, duracionBloques, cantidadAcompanantes, visitante);
        setCantidadKitsMateriales(cantidadKitsMateriales);
        setTematica(tematica);
    }

    //GETTERS AAA AA  DFASDJKF
    public String getTematica(){ return tematica; }

    public int getCantidadKitsMateriales(){ return  cantidadKitsMateriales; }


    //SETTERS
    public void setTematica(String tematica){
        if(tematica == null || (!tematica.equals("ceramica") && !tematica.equals("reposteria") && !tematica.equals("ilustracion"))){
            throw new IllegalArgumentException("El campo de tematica solamente puede ser ceramica, reposteria o ilustracion");
        }
        this.tematica = tematica;
    }

    public void setCantidadKitsMateriales(int cantidadKitsMateriales){
        if (cantidadKitsMateriales < 1 || cantidadKitsMateriales > 4){
            throw new IllegalArgumentException("La cantidad de materiales ingresados debe ser de 1 hasta 4");
        }
        this.cantidadKitsMateriales = cantidadKitsMateriales;
    }




    @Override
    public double calcularCosto() {
        return (5500 * duracionBloques) +
                (2500 * cantidadKitsMateriales) +
                (tematica.equals("ceramica") ? 2000 : 0);
    }

    @Override
    public void validarCondiciones() {

        // Validar temática
        if (tematica == null ||
                // validar que solo acepte ceramica, reposteria e ilustracion IGNORANDO MAYUS
                (!tematica.equalsIgnoreCase("ceramica") &&
                        !tematica.equalsIgnoreCase("reposteria") &&
                        !tematica.equalsIgnoreCase("ilustracion"))) {

            throw new IllegalArgumentException(
                    "La temática debe ser cerámica, repostería o ilustración."
            );
        }

        // Validar cantidad de kits
        if (cantidadKitsMateriales < 1 || cantidadKitsMateriales > 4) {
            throw new IllegalArgumentException(
                    "La cantidad de kits debe estar entre 1 y 4."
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
    }
}
