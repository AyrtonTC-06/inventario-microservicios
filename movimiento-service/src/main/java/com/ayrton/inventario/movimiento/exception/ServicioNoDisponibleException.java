package com.ayrton.inventario.movimiento.exception;

public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String servicio, Throwable causa) {
        super("El servicio " + servicio + " no está disponible en este momento", causa);
    }
}
