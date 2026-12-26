package com.ayrton.inventario.movimiento.controller;

import com.ayrton.inventario.movimiento.dto.MovimientoRequest;
import com.ayrton.inventario.movimiento.dto.MovimientoResponse;
import com.ayrton.inventario.movimiento.entity.EstadoMovimiento;
import com.ayrton.inventario.movimiento.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    @PostMapping
    public ResponseEntity<MovimientoResponse> registrar(@Valid @RequestBody MovimientoRequest request) {
        MovimientoResponse movimiento = movimientoService.registrar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(movimiento.id())
                .toUri();

        HttpStatus status = movimiento.estado() == EstadoMovimiento.COMPLETADO
                ? HttpStatus.CREATED
                : HttpStatus.UNPROCESSABLE_CONTENT;

        return ResponseEntity.status(status).location(location).body(movimiento);
    }

    @GetMapping("/{id}")
    public MovimientoResponse obtenerPorId(@PathVariable Long id) {
        return movimientoService.obtenerPorId(id);
    }

    @GetMapping("/producto/{productoId}")
    public PagedModel<MovimientoResponse> historialPorProducto(
            @PathVariable Long productoId,
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(movimientoService.listarPorProducto(productoId, pageable));
    }
}
