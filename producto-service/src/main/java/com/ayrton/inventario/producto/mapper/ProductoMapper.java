package com.ayrton.inventario.producto.mapper;

import com.ayrton.inventario.producto.dto.ProductoRequest;
import com.ayrton.inventario.producto.dto.ProductoResponse;
import com.ayrton.inventario.producto.entity.Categoria;
import com.ayrton.inventario.producto.entity.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequest request, Categoria categoria) {
        Producto producto = new Producto();
        producto.setSku(request.sku());
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setUnidadMedida(request.unidadMedida());
        producto.setCategoria(categoria);
        return producto;
    }

    public ProductoResponse toResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getSku(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getUnidadMedida(),
                producto.isActivo(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                producto.getFechaCreacion(),
                producto.getFechaActualizacion()
        );
    }
}
