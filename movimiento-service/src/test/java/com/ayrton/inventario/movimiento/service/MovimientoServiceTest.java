package com.ayrton.inventario.movimiento.service;

import com.ayrton.inventario.movimiento.client.InventarioClient;
import com.ayrton.inventario.movimiento.client.ProductoClient;
import com.ayrton.inventario.movimiento.client.dto.InventarioDto;
import com.ayrton.inventario.movimiento.client.dto.ProductoDto;
import com.ayrton.inventario.movimiento.dto.MovimientoRequest;
import com.ayrton.inventario.movimiento.dto.MovimientoResponse;
import com.ayrton.inventario.movimiento.entity.EstadoMovimiento;
import com.ayrton.inventario.movimiento.entity.Movimiento;
import com.ayrton.inventario.movimiento.entity.TipoMovimiento;
import com.ayrton.inventario.movimiento.exception.ResourceNotFoundException;
import com.ayrton.inventario.movimiento.exception.ServicioNoDisponibleException;
import com.ayrton.inventario.movimiento.mapper.MovimientoMapper;
import com.ayrton.inventario.movimiento.repository.MovimientoRepository;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private ProductoClient productoClient;

    @Mock
    private InventarioClient inventarioClient;

    @Spy
    private MovimientoMapper movimientoMapper = new MovimientoMapper();

    @Spy
    private CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults();

    @InjectMocks
    private MovimientoService movimientoService;

    private final MovimientoRequest salida = new MovimientoRequest(2L, TipoMovimiento.SALIDA, 5, "Venta");

    @BeforeEach
    void guardarDevuelveLoMismo() {
        lenient().when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void registrar_salidaConStock_quedaCompletado() {
        when(productoClient.obtenerPorId(2L)).thenReturn(new ProductoDto(2L, "BEB-002", "Inca Kola", true));
        when(inventarioClient.disminuir(eq(2L), any())).thenReturn(new InventarioDto(2L, 5, false));

        MovimientoResponse response = movimientoService.registrar(salida);

        assertThat(response.estado()).isEqualTo(EstadoMovimiento.COMPLETADO);
        assertThat(response.detalleError()).isNull();
        verify(inventarioClient).disminuir(eq(2L), any());
        verify(inventarioClient, never()).aumentar(any(), any());
        verify(movimientoRepository, times(2)).save(any(Movimiento.class));
    }

    @Test
    void registrar_productoInexistente_lanza404YNoGuardaNada() {
        when(productoClient.obtenerPorId(2L)).thenThrow(FeignException.NotFound.class);

        assertThatThrownBy(() -> movimientoService.registrar(salida))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(movimientoRepository, never()).save(any());
        verifyNoInteractions(inventarioClient);
    }

    @Test
    void registrar_productoServiceCaido_lanza503YNoGuardaNada() {
        when(productoClient.obtenerPorId(2L)).thenThrow(RetryableException.class);

        assertThatThrownBy(() -> movimientoService.registrar(salida))
                .isInstanceOf(ServicioNoDisponibleException.class);

        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void registrar_stockInsuficiente_quedaFallidoConElDetalleDeInventario() {
        when(productoClient.obtenerPorId(2L)).thenReturn(new ProductoDto(2L, "BEB-002", "Inca Kola", true));
        FeignException.Conflict conflicto = mock(FeignException.Conflict.class);
        when(conflicto.contentUTF8()).thenReturn("Stock insuficiente para el producto 2");
        when(inventarioClient.disminuir(eq(2L), any())).thenThrow(conflicto);

        MovimientoResponse response = movimientoService.registrar(salida);

        assertThat(response.estado()).isEqualTo(EstadoMovimiento.FALLIDO);
        assertThat(response.detalleError()).contains("Stock insuficiente");
        verify(movimientoRepository, times(2)).save(any(Movimiento.class));
    }

    @Test
    void registrar_inventarioCaido_quedaFallidoPorNoDisponible() {
        when(productoClient.obtenerPorId(2L)).thenReturn(new ProductoDto(2L, "BEB-002", "Inca Kola", true));
        when(inventarioClient.disminuir(eq(2L), any())).thenThrow(RetryableException.class);

        MovimientoResponse response = movimientoService.registrar(salida);

        assertThat(response.estado()).isEqualTo(EstadoMovimiento.FALLIDO);
        assertThat(response.detalleError()).startsWith("inventario-service no disponible");
    }

    @Test
    void registrar_conCircuitoAbierto_noLlamaAInventarioYQuedaFallido() {
        when(productoClient.obtenerPorId(2L)).thenReturn(new ProductoDto(2L, "BEB-002", "Inca Kola", true));
        circuitBreakerRegistry.circuitBreaker("inventario").transitionToOpenState();

        MovimientoResponse response = movimientoService.registrar(salida);

        assertThat(response.estado()).isEqualTo(EstadoMovimiento.FALLIDO);
        assertThat(response.detalleError()).contains("circuito abierto");
        verifyNoInteractions(inventarioClient);
    }
}
