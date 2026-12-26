package com.ayrton.inventario.inventario.controller;

import com.ayrton.inventario.inventario.dto.InventarioRequest;
import com.ayrton.inventario.inventario.dto.InventarioResponse;
import com.ayrton.inventario.inventario.dto.MovimientoStockRequest;
import com.ayrton.inventario.inventario.dto.StockMinimoRequest;
import com.ayrton.inventario.inventario.service.InventarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    public PagedModel<InventarioResponse> listar(
            @PageableDefault(size = 10, sort = "productoId") Pageable pageable) {
        return new PagedModel<>(inventarioService.listar(pageable));
    }

    @GetMapping("/producto/{productoId}")
    public InventarioResponse obtenerPorProducto(@PathVariable Long productoId) {
        return inventarioService.obtenerPorProductoId(productoId);
    }

    @GetMapping("/bajo-minimo")
    public List<InventarioResponse> listarBajoMinimo() {
        return inventarioService.listarBajoMinimo();
    }

    @PostMapping
    public ResponseEntity<InventarioResponse> crear(@Valid @RequestBody InventarioRequest request) {
        InventarioResponse creado = inventarioService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/producto/{productoId}")
                .buildAndExpand(creado.productoId())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PostMapping("/producto/{productoId}/aumentar")
    public InventarioResponse aumentar(@PathVariable Long productoId,
                                       @Valid @RequestBody MovimientoStockRequest request) {
        return inventarioService.aumentar(productoId, request.unidades());
    }

    @PostMapping("/producto/{productoId}/disminuir")
    public InventarioResponse disminuir(@PathVariable Long productoId,
                                        @Valid @RequestBody MovimientoStockRequest request) {
        return inventarioService.disminuir(productoId, request.unidades());
    }

    @PutMapping("/producto/{productoId}/stock-minimo")
    public InventarioResponse actualizarStockMinimo(@PathVariable Long productoId,
                                                    @Valid @RequestBody StockMinimoRequest request) {
        return inventarioService.actualizarStockMinimo(productoId, request.stockMinimo());
    }
}
