package com.ayrton.inventario.movimiento.service;

import com.ayrton.inventario.movimiento.client.InventarioClient;
import com.ayrton.inventario.movimiento.client.ProductoClient;
import com.ayrton.inventario.movimiento.client.dto.MovimientoStockRequest;
import com.ayrton.inventario.movimiento.dto.MovimientoRequest;
import com.ayrton.inventario.movimiento.dto.MovimientoResponse;
import com.ayrton.inventario.movimiento.entity.Movimiento;
import com.ayrton.inventario.movimiento.exception.ResourceNotFoundException;
import com.ayrton.inventario.movimiento.exception.ServicioNoDisponibleException;
import com.ayrton.inventario.movimiento.mapper.MovimientoMapper;
import com.ayrton.inventario.movimiento.repository.MovimientoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoService {

    private static final int MAX_DETALLE = 500;

    private final MovimientoRepository movimientoRepository;
    private final MovimientoMapper movimientoMapper;
    private final ProductoClient productoClient;
    private final InventarioClient inventarioClient;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public Page<MovimientoResponse> listarPorProducto(Long productoId, Pageable pageable) {
        return movimientoRepository.findByProductoId(productoId, pageable)
                .map(movimientoMapper::toResponse);
    }

    public MovimientoResponse obtenerPorId(Long id) {
        return movimientoRepository.findById(id)
                .map(movimientoMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", id));
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public MovimientoResponse registrar(MovimientoRequest request) {
        // Paso 1: validar que el producto existe (antes de guardar nada)
        verificarProducto(request.productoId());

        // Paso 2: registrar el movimiento como PENDIENTE (commit inmediato)
        Movimiento movimiento = movimientoRepository.save(movimientoMapper.toEntity(request));

        // Paso 3: aplicar el cambio de stock, protegido por el circuit breaker
        try {
            circuitBreakerRegistry.circuitBreaker("inventario")
                    .executeRunnable(() -> aplicarEnInventario(movimiento));
            movimiento.completar();
        } catch (FeignException.NotFound | FeignException.Conflict e) {
            // Rechazo de negocio: no existe inventario o el stock es insuficiente
            movimiento.fallar(recortar(e.contentUTF8()));
        } catch (CallNotPermittedException e) {
            // Circuito ABIERTO: ni siquiera intentamos llamar
            log.warn("Circuito abierto: no se llama a inventario-service (movimiento {})", movimiento.getId());
            movimiento.fallar("inventario-service no disponible temporalmente (circuito abierto)");
        } catch (FeignException e) {
            // Problema técnico: inventario caído, timeout, error 500...
            log.error("Error llamando a inventario-service para el movimiento {}", movimiento.getId(), e);
            movimiento.fallar("inventario-service no disponible: " + e.status());
        }

        // Paso 4: guardar el estado final (COMPLETADO o FALLIDO)
        return movimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }

    private void verificarProducto(Long productoId) {
        try {
            productoClient.obtenerPorId(productoId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Producto", productoId);
        } catch (FeignException e) {
            throw new ServicioNoDisponibleException("producto-service", e);
        }
    }

    private void aplicarEnInventario(Movimiento movimiento) {
        MovimientoStockRequest body = new MovimientoStockRequest(movimiento.getCantidad());
        switch (movimiento.getTipo()) {
            case ENTRADA -> inventarioClient.aumentar(movimiento.getProductoId(), body);
            case SALIDA -> inventarioClient.disminuir(movimiento.getProductoId(), body);
        }
    }

    private String recortar(String texto) {
        return texto.length() <= MAX_DETALLE ? texto : texto.substring(0, MAX_DETALLE);
    }
}
