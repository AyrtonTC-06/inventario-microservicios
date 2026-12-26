package com.ayrton.inventario.inventario.dto;

import java.time.LocalDateTime;

public record InventarioResponse(
        Long id,
        Long productoId,
        int cantidad,
        int stockMinimo,
        boolean bajoMinimo,
        Long version,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {}
