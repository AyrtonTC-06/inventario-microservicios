package com.ayrton.inventario.inventario.repository;

import com.ayrton.inventario.inventario.TestcontainersConfiguration;
import com.ayrton.inventario.inventario.entity.Inventario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class InventarioRepositoryTest {

    @Autowired
    private InventarioRepository inventarioRepository;

    @BeforeEach
    void limpiar() {
        inventarioRepository.deleteAll();
    }

    @Test
    void dosUsuariosModificanLaMismaVersion_elSegundoFallaYElStockQuedaCorrecto() {
        Long id = inventarioRepository.save(new Inventario(1L, 10, 3)).getId();

        // Los dos "usuarios" leen el mismo registro, ambos con version 0
        Inventario copiaUsuarioA = inventarioRepository.findById(id).orElseThrow();
        Inventario copiaUsuarioB = inventarioRepository.findById(id).orElseThrow();
        assertThat(copiaUsuarioA.getVersion()).isEqualTo(copiaUsuarioB.getVersion()).isZero();

        // A guarda primero: OK, la versión pasa a 1
        copiaUsuarioA.disminuir(3);
        inventarioRepository.save(copiaUsuarioA);

        // B intenta guardar con su copia desactualizada (version 0): rechazado
        copiaUsuarioB.disminuir(5);
        assertThatThrownBy(() -> inventarioRepository.save(copiaUsuarioB))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        // En la BD solo quedó el cambio de A: 10 - 3 = 7. El de B no pisó nada
        Inventario enBaseDeDatos = inventarioRepository.findById(id).orElseThrow();
        assertThat(enBaseDeDatos.getCantidad()).isEqualTo(7);
        assertThat(enBaseDeDatos.getVersion()).isEqualTo(1L);
    }

    @Test
    void findBajoStockMinimo_devuelveSoloLosQueEstanEnOBajoElMinimo() {
        inventarioRepository.save(new Inventario(1L, 2, 3));   // bajo el mínimo
        inventarioRepository.save(new Inventario(2L, 3, 3));   // justo en el mínimo
        inventarioRepository.save(new Inventario(3L, 50, 3));  // stock sano

        assertThat(inventarioRepository.findBajoStockMinimo())
                .extracting(Inventario::getProductoId)
                .containsExactlyInAnyOrder(1L, 2L);
    }
}
