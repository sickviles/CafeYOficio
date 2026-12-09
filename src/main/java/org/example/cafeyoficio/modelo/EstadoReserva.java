package org.example.cafeyoficio.modelo;


public enum EstadoReserva {
    // es un tipo especial de clase que sirve para representar una lista cerrada
    // y fija de constantes (valores que no cambian y no admiten texto libre).
    // Ocupamos esta propuesta para no usar string y tener errores humanos
    SOLICITADA,
    CONFIRMADA,
    EN_CURSO,
    COMPLETADA
}