package com.ayrton.inventario.producto.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoResponse(
        Long id,
        String sku,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String unidadMedida,
        boolean activo,
        Long categoriaId,
        String categoriaNombre,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {}
