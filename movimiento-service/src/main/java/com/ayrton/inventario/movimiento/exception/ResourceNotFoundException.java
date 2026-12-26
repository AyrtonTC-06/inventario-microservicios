package com.ayrton.inventario.movimiento.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String recurso, Object id) {
        super("%s con id %s no encontrado".formatted(recurso, id));
    }
}
