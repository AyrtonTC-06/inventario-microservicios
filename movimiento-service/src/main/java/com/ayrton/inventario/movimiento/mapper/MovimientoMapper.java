package com.ayrton.inventario.movimiento.mapper;

import com.ayrton.inventario.movimiento.dto.MovimientoRequest;
import com.ayrton.inventario.movimiento.dto.MovimientoResponse;
import com.ayrton.inventario.movimiento.entity.Movimiento;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public Movimiento toEntity(MovimientoRequest request) {
        return new Movimiento(request.productoId(), request.tipo(), request.cantidad(), request.motivo());
    }

    public MovimientoResponse toResponse(Movimiento movimiento) {
        return new MovimientoResponse(
                movimiento.getId(),
                movimiento.getProductoId(),
                movimiento.getTipo(),
                movimiento.getCantidad(),
                movimiento.getMotivo(),
                movimiento.getEstado(),
                movimiento.getDetalleError(),
                movimiento.getFechaCreacion()
        );
    }
}
