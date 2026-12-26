package com.ayrton.inventario.movimiento.client.dto;

public record ProductoDto(
        Long id,
        String sku,
        String nombre,
        boolean activo
) {}
