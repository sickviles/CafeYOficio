package org.example.cafeyoficio.modelo;

public abstract class ReservaServicio implements  Tarifable{

    // atributos protected para que sean accesibles para las clases hijas
    protected String codigoReserva, franjaHoraria;
    protected int duracionBloques, cantidadAcompanantes;
    protected EstadoReserva estado;
    protected Visitante visitante;


        // Constructor
        public ReservaServicio(String codigoReserva, String franjaHoraria,
                               int duracionBloques, int cantidadAcompanantes, Visitante visitante) {
            // El constructor lo arme a base de los setters para poder manejar los errores
            // Para luego manejarlos afuera en el controller en el caso de que un dato este mal ingresado
            setCodigoReserva(codigoReserva);
            setFranjaHoraria(franjaHoraria);
            setDuracionBloques(duracionBloques);
            setCantidadAcompanantes(cantidadAcompanantes);
            setVisitante(visitante);
            this.estado = EstadoReserva.SOLICITADA;
        }

        // Getters
        public String getCodigoReserva() {
            return codigoReserva;
        }

        public String getFranjaHoraria() {
            return franjaHoraria;
        }

        public int getDuracionBloques() {
            return duracionBloques;
        }

        public int getCantidadAcompanantes() {
            return cantidadAcompanantes;
        }

        public EstadoReserva getEstado() {
            return estado;
        }

        // Setters
        public void setCodigoReserva(String codigoReserva) {
            // La funcion matches permite verificar el formato de de una cadefa de texto
            // Aqui un link donde lei como usarlo
            // https://www-geeksforgeeks-org.translate.goog/java/string-matches-method-in-java-with-examples/?_x_tr_sl=en&_x_tr_tl=es&_x_tr_hl=es&_x_tr_pto=tc&_x_tr_hist=true
            if (codigoReserva == null || !codigoReserva.matches("TC-\\d{4}")) {
                throw new IllegalArgumentException(
                        "El código debe tener el formato TC-0000."
                );
            }
            this.codigoReserva = codigoReserva;
        }

        public void setFranjaHoraria(String franjaHoraria) {

            // validar que solo acepte mañana, tarde o noche. IGNORANDO MAYUS
            if (franjaHoraria == null ||
                    !(franjaHoraria.equalsIgnoreCase("mañana") ||
                            franjaHoraria.equalsIgnoreCase("tarde") ||
                            franjaHoraria.equalsIgnoreCase("noche"))) {

                throw new IllegalArgumentException(
                        "La franja horaria debe ser mañana, tarde o noche."
                );
            }
            this.franjaHoraria = franjaHoraria;
        }

        public void setDuracionBloques(int duracionBloques) {

            // validar numero entre el 1 y el 6
            if (duracionBloques < 1 || duracionBloques > 6) {
                throw new IllegalArgumentException(
                        "La duración debe estar entre 1 y 6 bloques."
                );
            }
            this.duracionBloques = duracionBloques;
        }

        public void setCantidadAcompanantes(int cantidadAcompanantes) {

            // validar entre 1 y 4
            if (cantidadAcompanantes < 1 || cantidadAcompanantes > 4) {
                throw new IllegalArgumentException(
                        "La cantidad de acompañantes debe estar entre 1 y 4."
                );
            }
            this.cantidadAcompanantes = cantidadAcompanantes;
        }


        //Se me olvido coloar el set del visitante para que quede asociado a la resrerva
        public void setVisitante(Visitante visitante) {
            if  (visitante == null) {
                throw new IllegalArgumentException("Visitante no debe ser nulo.");
            }
            this.visitante = visitante;
        }

        public Visitante getVisitante(){ return visitante;}

        // Setter de Estado (necesario para avanzar el estado o cargarlo desde la BD)
        public void setEstado(EstadoReserva estado) {
            if (estado == null) {
                throw new IllegalArgumentException("El estado de la reserva no puede ser nulo.");
            }
            this.estado = estado;
        }


    @Override
    public abstract double calcularCosto();
    @Override
    public abstract void validarCondiciones();


}

