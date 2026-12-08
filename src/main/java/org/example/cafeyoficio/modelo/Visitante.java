package org.example.cafeyoficio.modelo;

public class Visitante {
    private String rut, nombreCompleto, telefono;

    public Visitante(){

    }

    //Contructor
    public Visitante(String rut, String nombreCompleto, String telefono){
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public String getNombreCompleto() { return nombreCompleto; }

    public String getTelefono() { return telefono; }


    public void setRut(String rut) {

        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        String rutLimpio = rut.trim().replace(".", "").replace("-", "")
                .toUpperCase();
        if (!rutLimpio.matches("\\d{7,8}[0-9K]")) {
            throw new IllegalArgumentException(
                    "El formato del RUT no es válido."
            );
        }
        this.rut = rutLimpio.substring(0, rutLimpio.length() - 1)
                + "-" + rutLimpio.charAt(rutLimpio.length() - 1);
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 9 dígitos numéricos."
            );
        }
        this.telefono = telefono.trim();
    }



}
