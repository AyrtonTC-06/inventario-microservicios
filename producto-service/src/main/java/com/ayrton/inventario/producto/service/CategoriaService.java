package com.ayrton.inventario.producto.service;

import com.ayrton.inventario.producto.dto.CategoriaRequest;
import com.ayrton.inventario.producto.dto.CategoriaResponse;
import com.ayrton.inventario.producto.entity.Categoria;
import com.ayrton.inventario.producto.exception.DuplicateResourceException;
import com.ayrton.inventario.producto.exception.ResourceNotFoundException;
import com.ayrton.inventario.producto.mapper.CategoriaMapper;
import com.ayrton.inventario.producto.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll(Sort.by("nombre")).stream()
                .map(categoriaMapper::toResponse)
                .toList();
    }

    public CategoriaResponse obtenerPorId(Long id) {
        return categoriaMapper.toResponse(buscarPorId(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        validarNombreUnico(request.nombre());
        Categoria guardada = categoriaRepository.save(categoriaMapper.toEntity(request));
        return categoriaMapper.toResponse(guardada);
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarPorId(id);

        if (!categoria.getNombre().equalsIgnoreCase(request.nombre())) {
            validarNombreUnico(request.nombre());
        }

        categoria.setNombre(request.nombre());
        categoria.setDescripcion(request.descripcion());
        return categoriaMapper.toResponse(categoria);
    }

    private Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }

    private void validarNombreUnico(String nombre) {
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new DuplicateResourceException(
                    "Ya existe una categoría con nombre '%s'".formatted(nombre));
        }
    }
}
