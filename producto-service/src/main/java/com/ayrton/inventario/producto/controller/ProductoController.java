package com.ayrton.inventario.producto.controller;

import com.ayrton.inventario.producto.dto.ProductoRequest;
import com.ayrton.inventario.producto.dto.ProductoResponse;
import com.ayrton.inventario.producto.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public PagedModel<ProductoResponse> listar(
            @ParameterObject @PageableDefault(size = 10, sort = "nombre") Pageable pageable) {
        return new PagedModel<>(productoService.listar(pageable));
    }

    @GetMapping("/buscar")
    public PagedModel<ProductoResponse> buscarPorNombre(
            @RequestParam String nombre,
            @ParameterObject @PageableDefault(size = 10, sort = "nombre") Pageable pageable) {
        return new PagedModel<>(productoService.buscarPorNombre(nombre, pageable));
    }

    @GetMapping("/categoria/{categoriaId}")
    public PagedModel<ProductoResponse> listarPorCategoria(
            @PathVariable Long categoriaId,
            @ParameterObject @PageableDefault(size = 10, sort = "nombre") Pageable pageable) {
        return new PagedModel<>(productoService.listarPorCategoria(categoriaId, pageable));
    }

    @GetMapping("/{id}")
    public ProductoResponse obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse creado = productoService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id,
                                       @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
