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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Spy
    private ProductoMapper productoMapper = new ProductoMapper();

    @InjectMocks
    private ProductoService productoService;

    private Categoria categoria;
    private ProductoRequest request;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        request = new ProductoRequest("BEB-001", "Coca Cola 500ml", null,
                new BigDecimal("3.50"), "UNIDAD", 1L);
    }

    @Test
    @DisplayName("crear: guarda el producto y devuelve el response cuando los datos son válidos")
    void crear_datosValidos_devuelveResponse() {
        // given
        when(productoRepository.existsBySku("BEB-001")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto producto = invocation.getArgument(0);
            producto.setId(10L);
            return producto;
        });

        // when
        ProductoResponse response = productoService.crear(request);

        // then
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.sku()).isEqualTo("BEB-001");
        assertThat(response.categoriaNombre()).isEqualTo("Bebidas");
        assertThat(response.activo()).isTrue();
    }

    @Test
    @DisplayName("crear: lanza DuplicateResourceException y no guarda si el SKU ya existe")
    void crear_skuDuplicado_lanzaExcepcion() {
        // given
        when(productoRepository.existsBySku("BEB-001")).thenReturn(true);

        // when / then
        assertThatThrownBy(() -> productoService.crear(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("BEB-001");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear: lanza ResourceNotFoundException si la categoría no existe")
    void crear_categoriaInexistente_lanzaExcepcion() {
        // given
        when(productoRepository.existsBySku("BEB-001")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> productoService.crear(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Categoria con id 1 no encontrado");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: marca el producto como inactivo (borrado lógico)")
    void eliminar_productoActivo_loMarcaInactivo() {
        // given
        Producto producto = new Producto();
        producto.setId(10L);
        producto.setCategoria(categoria);
        when(productoRepository.findByIdAndActivoTrue(10L)).thenReturn(Optional.of(producto));

        // when
        productoService.eliminar(10L);

        // then
        assertThat(producto.isActivo()).isFalse();
        verify(productoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("obtenerPorId: lanza ResourceNotFoundException si no existe o está inactivo")
    void obtenerPorId_inexistente_lanzaExcepcion() {
        // given
        when(productoRepository.findByIdAndActivoTrue(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> productoService.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
