package com.ayrton.inventario.movimiento.dto;

import com.ayrton.inventario.movimiento.entity.EstadoMovimiento;
import com.ayrton.inventario.movimiento.entity.TipoMovimiento;

import java.time.LocalDateTime;

public record MovimientoResponse(
        Long id,
        Long productoId,
        TipoMovimiento tipo,
        int cantidad,
        String motivo,
        EstadoMovimiento estado,
        String detalleError,
        LocalDateTime fechaCreacion
) {}
