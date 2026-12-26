package com.ayrton.inventario.inventario.service;

import com.ayrton.inventario.inventario.dto.InventarioRequest;
import com.ayrton.inventario.inventario.dto.InventarioResponse;
import com.ayrton.inventario.inventario.entity.Inventario;
import com.ayrton.inventario.inventario.exception.DuplicateResourceException;
import com.ayrton.inventario.inventario.exception.ResourceNotFoundException;
import com.ayrton.inventario.inventario.mapper.InventarioMapper;
import com.ayrton.inventario.inventario.repository.InventarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final InventarioMapper inventarioMapper;

    public Page<InventarioResponse> listar(Pageable pageable) {
        return inventarioRepository.findAll(pageable)
                .map(inventarioMapper::toResponse);
    }

    public InventarioResponse obtenerPorProductoId(Long productoId) {
        return inventarioMapper.toResponse(buscarPorProductoId(productoId));
    }

    public List<InventarioResponse> listarBajoMinimo() {
        return inventarioRepository.findBajoStockMinimo().stream()
                .map(inventarioMapper::toResponse)
                .toList();
    }

    @Transactional
    public InventarioResponse crear(InventarioRequest request) {
        if (inventarioRepository.existsByProductoId(request.productoId())) {
            throw new DuplicateResourceException(
                    "Ya existe inventario para el producto " + request.productoId());
        }
        Inventario guardado = inventarioRepository.save(inventarioMapper.toEntity(request));
        return inventarioMapper.toResponse(guardado);
    }

    @Transactional
    public InventarioResponse aumentar(Long productoId, int unidades) {
        Inventario inventario = buscarPorProductoId(productoId);
        inventario.aumentar(unidades);
        inventarioRepository.flush();
        return inventarioMapper.toResponse(inventario);
    }

    @Transactional
    public InventarioResponse disminuir(Long productoId, int unidades) {
        Inventario inventario = buscarPorProductoId(productoId);
        inventario.disminuir(unidades);
        inventarioRepository.flush();
        return inventarioMapper.toResponse(inventario);
    }

    @Transactional
    public InventarioResponse actualizarStockMinimo(Long productoId, int nuevoMinimo) {
        Inventario inventario = buscarPorProductoId(productoId);
        inventario.actualizarStockMinimo(nuevoMinimo);
        inventarioRepository.flush();
        return inventarioMapper.toResponse(inventario);
    }

    private Inventario buscarPorProductoId(Long productoId) {
        return inventarioRepository.findByProductoId(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventario del producto", productoId));
    }
}
