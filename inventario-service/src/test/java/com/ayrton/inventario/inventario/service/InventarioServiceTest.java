package com.ayrton.inventario.inventario.service;

import com.ayrton.inventario.inventario.dto.InventarioRequest;
import com.ayrton.inventario.inventario.dto.InventarioResponse;
import com.ayrton.inventario.inventario.entity.Inventario;
import com.ayrton.inventario.inventario.exception.DuplicateResourceException;
import com.ayrton.inventario.inventario.exception.ResourceNotFoundException;
import com.ayrton.inventario.inventario.exception.StockInsuficienteException;
import com.ayrton.inventario.inventario.mapper.InventarioMapper;
import com.ayrton.inventario.inventario.repository.InventarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Spy
    private InventarioMapper inventarioMapper = new InventarioMapper();

    @InjectMocks
    private InventarioService inventarioService;

    @Test
    void crear_conProductoNuevo_guardaYDevuelveResponse() {
        InventarioRequest request = new InventarioRequest(2L, 10, 3);
        when(inventarioRepository.existsByProductoId(2L)).thenReturn(false);
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(inv -> inv.getArgument(0));

        InventarioResponse response = inventarioService.crear(request);

        assertThat(response.productoId()).isEqualTo(2L);
        assertThat(response.cantidad()).isEqualTo(10);
        assertThat(response.bajoMinimo()).isFalse();
        verify(inventarioRepository).save(any(Inventario.class));
    }

    @Test
    void crear_conProductoQueYaTieneInventario_lanzaDuplicateYNoGuarda() {
        InventarioRequest request = new InventarioRequest(2L, 10, 3);
        when(inventarioRepository.existsByProductoId(2L)).thenReturn(true);

        assertThatThrownBy(() -> inventarioService.crear(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("producto 2");

        verify(inventarioRepository, never()).save(any());
    }

    @Test
    void obtenerPorProductoId_noExistente_lanzaNotFound() {
        when(inventarioRepository.findByProductoId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventarioService.obtenerPorProductoId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void disminuir_conStockSuficiente_restaYHaceFlush() {
        Inventario inventario = new Inventario(2L, 10, 3);
        when(inventarioRepository.findByProductoId(2L)).thenReturn(Optional.of(inventario));

        InventarioResponse response = inventarioService.disminuir(2L, 8);

        assertThat(response.cantidad()).isEqualTo(2);
        assertThat(response.bajoMinimo()).isTrue();
        verify(inventarioRepository).flush();
        verify(inventarioRepository, never()).save(any());
    }

    @Test
    void disminuir_conStockInsuficiente_lanzaExcepcionYNoHaceFlush() {
        Inventario inventario = new Inventario(2L, 2, 3);
        when(inventarioRepository.findByProductoId(2L)).thenReturn(Optional.of(inventario));

        assertThatThrownBy(() -> inventarioService.disminuir(2L, 5))
                .isInstanceOf(StockInsuficienteException.class);

        verify(inventarioRepository, never()).flush();
    }

    @Test
    void aumentar_cuandoHayConflictoDeVersion_propagaLaExcepcion() {
        Inventario inventario = new Inventario(2L, 10, 3);
        when(inventarioRepository.findByProductoId(2L)).thenReturn(Optional.of(inventario));
        doThrow(new ObjectOptimisticLockingFailureException(Inventario.class, 1L))
                .when(inventarioRepository).flush();

        assertThatThrownBy(() -> inventarioService.aumentar(2L, 5))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
