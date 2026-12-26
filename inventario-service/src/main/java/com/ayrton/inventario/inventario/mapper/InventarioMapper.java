package com.ayrton.inventario.inventario.mapper;

import com.ayrton.inventario.inventario.dto.InventarioRequest;
import com.ayrton.inventario.inventario.dto.InventarioResponse;
import com.ayrton.inventario.inventario.entity.Inventario;
import org.springframework.stereotype.Component;

@Component
public class InventarioMapper {

    public Inventario toEntity(InventarioRequest request) {
        return new Inventario(
                request.productoId(),
                request.cantidadInicial(),
                request.stockMinimo()
        );
    }

    public InventarioResponse toResponse(Inventario inventario) {
        return new InventarioResponse(
                inventario.getId(),
                inventario.getProductoId(),
                inventario.getCantidad(),
                inventario.getStockMinimo(),
                inventario.estaBajoMinimo(),
                inventario.getVersion(),
                inventario.getFechaCreacion(),
                inventario.getFechaActualizacion()
        );
    }
}
