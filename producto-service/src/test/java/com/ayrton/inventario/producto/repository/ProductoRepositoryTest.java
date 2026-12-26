package com.ayrton.inventario.producto.repository;

import com.ayrton.inventario.producto.TestcontainersConfiguration;
import com.ayrton.inventario.producto.entity.Categoria;
import com.ayrton.inventario.producto.entity.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    private Categoria bebidas;

    @BeforeEach
    void setUp() {
        bebidas = new Categoria();
        bebidas.setNombre("Bebidas");
        bebidas = categoriaRepository.save(bebidas);

        guardarProducto("BEB-001", "Coca Cola 500ml", "3.50", true);
        guardarProducto("BEB-002", "Inca Kola 1L", "5.90", true);
        guardarProducto("BEB-003", "Fanta 500ml", "3.00", false);
    }

    private Producto guardarProducto(String sku, String nombre, String precio, boolean activo) {
        Producto producto = new Producto();
        producto.setSku(sku);
        producto.setNombre(nombre);
        producto.setPrecio(new BigDecimal(precio));
        producto.setUnidadMedida("UNIDAD");
        producto.setActivo(activo);
        producto.setCategoria(bebidas);
        return productoRepository.save(producto);
    }

    @Test
    @DisplayName("findByActivoTrue: excluye inactivos y respeta orden y paginación")
    void findByActivoTrue_excluyeInactivosYOrdena() {
        Page<Producto> pagina = productoRepository.findByActivoTrue(
                PageRequest.of(0, 10, Sort.by("precio").descending()));

        assertThat(pagina.getTotalElements()).isEqualTo(2);
        assertThat(pagina.getContent())
                .extracting(Producto::getSku)
                .containsExactly("BEB-002", "BEB-001");
    }

    @Test
    @DisplayName("findByNombreContainingIgnoreCase: búsqueda parcial sin distinguir mayúsculas")
    void buscarPorNombre_parcialIgnoreCase() {
        Page<Producto> pagina = productoRepository
                .findByNombreContainingIgnoreCaseAndActivoTrue("KOLA", PageRequest.of(0, 10));

        assertThat(pagina.getContent())
                .extracting(Producto::getNombre)
                .containsExactly("Inca Kola 1L");
    }

    @Test
    @DisplayName("findByIdAndActivoTrue: no devuelve productos inactivos")
    void findByIdAndActivoTrue_inactivo_vacio() {
        Producto inactivo = productoRepository.findBySku("BEB-003").orElseThrow();

        assertThat(productoRepository.findByIdAndActivoTrue(inactivo.getId())).isEmpty();
    }

    @Test
    @DisplayName("existsBySku: true si existe (aunque esté inactivo), false si no")
    void existsBySku() {
        assertThat(productoRepository.existsBySku("BEB-003")).isTrue();
        assertThat(productoRepository.existsBySku("NO-EXISTE")).isFalse();
    }

    @Test
    @DisplayName("la BD rechaza un SKU duplicado (constraint unique)")
    void skuDuplicado_violaConstraint() {
        assertThatThrownBy(() -> {
            guardarProducto("BEB-001", "Otra Coca", "4.00", true);
            productoRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
