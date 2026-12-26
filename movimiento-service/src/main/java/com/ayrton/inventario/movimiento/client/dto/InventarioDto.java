package com.ayrton.inventario.movimiento.client.dto;

public record InventarioDto(
        Long productoId,
        int cantidad,
        boolean bajoMinimo
) {}
