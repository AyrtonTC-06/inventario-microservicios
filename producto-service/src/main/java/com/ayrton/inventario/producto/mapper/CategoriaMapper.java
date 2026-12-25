package com.ayrton.inventario.producto.mapper;

import com.ayrton.inventario.producto.dto.CategoriaRequest;
import com.ayrton.inventario.producto.dto.CategoriaResponse;
import com.ayrton.inventario.producto.entity.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public Categoria toEntity(CategoriaRequest request) {
        Categoria categoria = new Categoria();
        categoria.setNombre(request.nombre());
        categoria.setDescripcion(request.descripcion());
        return categoria;
    }

    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }
}
