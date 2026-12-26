package com.ayrton.inventario.inventario.entity;

import com.ayrton.inventario.inventario.exception.StockInsuficienteException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventarioTest {

    @Test
    void constructor_conDatosValidos_creaInventario() {
        Inventario inventario = new Inventario(1L, 10, 3);

        assertThat(inventario.getProductoId()).isEqualTo(1L);
        assertThat(inventario.getCantidad()).isEqualTo(10);
        assertThat(inventario.getStockMinimo()).isEqualTo(3);
    }

    @Test
    void constructor_conCantidadNegativa_lanzaExcepcion() {
        assertThatThrownBy(() -> new Inventario(1L, -1, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aumentar_sumaUnidades() {
        Inventario inventario = new Inventario(1L, 10, 3);

        inventario.aumentar(5);

        assertThat(inventario.getCantidad()).isEqualTo(15);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void aumentar_conUnidadesNoPositivas_lanzaExcepcion(int unidades) {
        Inventario inventario = new Inventario(1L, 10, 3);

        assertThatThrownBy(() -> inventario.aumentar(unidades))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayores a cero");
    }

    @Test
    void disminuir_restaUnidades() {
        Inventario inventario = new Inventario(1L, 10, 3);

        inventario.disminuir(4);

        assertThat(inventario.getCantidad()).isEqualTo(6);
    }

    @Test
    void disminuir_todoElStock_dejaCantidadEnCero() {
        Inventario inventario = new Inventario(1L, 10, 3);

        inventario.disminuir(10);

        assertThat(inventario.getCantidad()).isZero();
    }

    @Test
    void disminuir_masDeLoDisponible_lanzaExcepcionYNoModificaCantidad() {
        Inventario inventario = new Inventario(1L, 2, 3);

        assertThatThrownBy(() -> inventario.disminuir(5))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("disponible 2, solicitado 5");

        assertThat(inventario.getCantidad()).isEqualTo(2);
    }

    @Test
    void estaBajoMinimo_cuandoCantidadIgualAlMinimo_devuelveTrue() {
        Inventario inventario = new Inventario(1L, 3, 3);

        assertThat(inventario.estaBajoMinimo()).isTrue();
    }

    @Test
    void estaBajoMinimo_cuandoCantidadMayorAlMinimo_devuelveFalse() {
        Inventario inventario = new Inventario(1L, 4, 3);

        assertThat(inventario.estaBajoMinimo()).isFalse();
    }

    @Test
    void actualizarStockMinimo_conValorNegativo_lanzaExcepcion() {
        Inventario inventario = new Inventario(1L, 10, 3);

        assertThatThrownBy(() -> inventario.actualizarStockMinimo(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
