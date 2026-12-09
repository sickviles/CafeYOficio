package org.example.cafeyoficio.modelo;

public class Visitante {

    // atributos
    private String rut, nombreCompleto, telefono;

    // constructor vacio
    public Visitante(){

    }

    //Contructor
    public Visitante(String rut, String nombreCompleto, String telefono){
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    // getters

    public String getRut() { return rut; }

    public String getNombreCompleto() { return nombreCompleto; }

    public String getTelefono() { return telefono; }

    // setters
    public void setRut(String rut) {
        // verificar que no este nulo ni vacio
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }

        // quita puntos y guiones, lo dejamos en mayus
        String rutLimpio = rut.trim().replace(".", "").replace("-", "")
                .toUpperCase();

        // expresión regular (Regex) para revisar de una sola vez si un texto cumple con un
        // formato específico, es como una plantilla
        if (!rutLimpio.matches("\\d{7,8}[0-9K]")) {
            // \d significa "cualquier dígito numérico" del 0 al 9
            // {7,8} significa "mínimo 7 veces y máximo 8 veces"
            // los [] = un solo carácter que sea cualquiera de los que están adentro
            // exige un número del 0 al 9 o la letra K

            throw new IllegalArgumentException(
                    "El formato del RUT no es válido."
            );
        }
        this.rut = rutLimpio.substring(0, rutLimpio.length() - 1)
                + "-" + rutLimpio.charAt(rutLimpio.length() - 1);
    }

    public void setNombreCompleto(String nombreCompleto) {

        // validar que no este vacio
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public void setTelefono(String telefono) {

        // validar que tenga exactamente 9 digitos
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 9 dígitos numéricos."
            );
        }
        this.telefono = telefono.trim();
    }



}
