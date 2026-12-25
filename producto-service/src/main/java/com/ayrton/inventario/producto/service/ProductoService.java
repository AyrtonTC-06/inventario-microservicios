package com.ayrton.inventario.producto.service;

import com.ayrton.inventario.producto.dto.ProductoRequest;
import com.ayrton.inventario.producto.dto.ProductoResponse;
import com.ayrton.inventario.producto.entity.Categoria;
import com.ayrton.inventario.producto.entity.Producto;
import com.ayrton.inventario.producto.exception.DuplicateResourceException;
import com.ayrton.inventario.producto.exception.ResourceNotFoundException;
import com.ayrton.inventario.producto.mapper.ProductoMapper;
import com.ayrton.inventario.producto.repository.CategoriaRepository;
import com.ayrton.inventario.producto.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoMapper productoMapper;

    public Page<ProductoResponse> listar(Pageable pageable) {
        return productoRepository.findByActivoTrue(pageable)
                .map(productoMapper::toResponse);
    }

    public Page<ProductoResponse> listarPorCategoria(Long categoriaId, Pageable pageable) {
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new ResourceNotFoundException("Categoria", categoriaId);
        }
        return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId, pageable)
                .map(productoMapper::toResponse);
    }

    public Page<ProductoResponse> buscarPorNombre(String nombre, Pageable pageable) {
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre, pageable)
                .map(productoMapper::toResponse);
    }

    public ProductoResponse obtenerPorId(Long id) {
        return productoMapper.toResponse(buscarActivo(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        validarSkuUnico(request.sku());
        Categoria categoria = buscarCategoria(request.categoriaId());

        Producto guardado = productoRepository.save(productoMapper.toEntity(request, categoria));
        return productoMapper.toResponse(guardado);
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarActivo(id);

        if (!producto.getSku().equals(request.sku())) {
            validarSkuUnico(request.sku());
        }
        if (!producto.getCategoria().getId().equals(request.categoriaId())) {
            producto.setCategoria(buscarCategoria(request.categoriaId()));
        }

        producto.setSku(request.sku());
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setUnidadMedida(request.unidadMedida());

        productoRepository.flush();
        return productoMapper.toResponse(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarActivo(id);
        producto.setActivo(false);
    }

    private Producto buscarActivo(Long id) {
        return productoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }

    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", categoriaId));
    }

    private void validarSkuUnico(String sku) {
        if (productoRepository.existsBySku(sku)) {
            throw new DuplicateResourceException(
                    "Ya existe un producto con SKU '%s'".formatted(sku));
        }
    }
}
