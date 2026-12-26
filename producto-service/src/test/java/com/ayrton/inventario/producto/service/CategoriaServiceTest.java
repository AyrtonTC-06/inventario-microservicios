package com.ayrton.inventario.producto.service;

import com.ayrton.inventario.producto.dto.CategoriaRequest;
import com.ayrton.inventario.producto.dto.CategoriaResponse;
import com.ayrton.inventario.producto.entity.Categoria;
import com.ayrton.inventario.producto.exception.DuplicateResourceException;
import com.ayrton.inventario.producto.exception.ResourceNotFoundException;
import com.ayrton.inventario.producto.mapper.CategoriaMapper;
import com.ayrton.inventario.producto.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Spy
    private CategoriaMapper categoriaMapper = new CategoriaMapper();

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria bebidas;

    @BeforeEach
    void setUp() {
        bebidas = new Categoria();
        bebidas.setId(1L);
        bebidas.setNombre("Bebidas");
        bebidas.setDescripcion("Gaseosas y jugos");
    }

    @Test
    @DisplayName("crear: guarda y devuelve el response cuando el nombre no existe")
    void crear_nombreNuevo_devuelveResponse() {
        // given
        CategoriaRequest request = new CategoriaRequest("Snacks", "Papitas y galletas");
        when(categoriaRepository.existsByNombreIgnoreCase("Snacks")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> {
            Categoria categoria = invocation.getArgument(0);
            categoria.setId(2L);
            return categoria;
        });

        // when
        CategoriaResponse response = categoriaService.crear(request);

        // then
        assertThat(response.id()).isEqualTo(2L);
        assertThat(response.nombre()).isEqualTo("Snacks");
        assertThat(response.descripcion()).isEqualTo("Papitas y galletas");
    }

    @Test
    @DisplayName("crear: lanza DuplicateResourceException y no guarda si el nombre ya existe")
    void crear_nombreDuplicado_lanzaExcepcion() {
        // given
        CategoriaRequest request = new CategoriaRequest("bebidas", null);
        when(categoriaRepository.existsByNombreIgnoreCase("bebidas")).thenReturn(true);

        // when / then
        assertThatThrownBy(() -> categoriaService.crear(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("bebidas");

        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: lanza DuplicateResourceException si el nuevo nombre ya existe")
    void actualizar_nombreDeOtraCategoria_lanzaExcepcion() {
        // given
        CategoriaRequest request = new CategoriaRequest("Snacks", null);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(bebidas));
        when(categoriaRepository.existsByNombreIgnoreCase("Snacks")).thenReturn(true);

        // when / then
        assertThatThrownBy(() -> categoriaService.actualizar(1L, request))
                .isInstanceOf(DuplicateResourceException.class);

        // la entidad no debe haberse modificado
        assertThat(bebidas.getNombre()).isEqualTo("Bebidas");
    }

    @Test
    @DisplayName("actualizar: sin cambiar el nombre no valida duplicados (evita el falso 409)")
    void actualizar_mismoNombre_noValidaDuplicado() {
        // given: mismo nombre (solo cambian mayúsculas) y nueva descripción
        CategoriaRequest request = new CategoriaRequest("BEBIDAS", "Nueva descripción");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(bebidas));

        // when
        CategoriaResponse response = categoriaService.actualizar(1L, request);

        // then
        assertThat(response.descripcion()).isEqualTo("Nueva descripción");
        verify(categoriaRepository, never()).existsByNombreIgnoreCase(anyString());
    }

    @Test
    @DisplayName("actualizar: modifica la entidad por dirty checking, sin llamar a save")
    void actualizar_datosValidos_modificaEntidadSinSave() {
        // given
        CategoriaRequest request = new CategoriaRequest("Bebidas y licores", "Todo tipo de bebidas");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(bebidas));
        when(categoriaRepository.existsByNombreIgnoreCase("Bebidas y licores")).thenReturn(false);

        // when
        categoriaService.actualizar(1L, request);

        // then
        assertThat(bebidas.getNombre()).isEqualTo("Bebidas y licores");
        assertThat(bebidas.getDescripcion()).isEqualTo("Todo tipo de bebidas");
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerPorId: lanza ResourceNotFoundException si la categoría no existe")
    void obtenerPorId_inexistente_lanzaExcepcion() {
        // given
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> categoriaService.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Categoria con id 99 no encontrado");
    }
}
