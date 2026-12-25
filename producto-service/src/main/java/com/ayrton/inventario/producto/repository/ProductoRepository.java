package com.ayrton.inventario.producto.repository;

import com.ayrton.inventario.producto.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsBySku(String sku);

    @EntityGraph(attributePaths = "categoria")
    Optional<Producto> findBySku(String sku);

    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findByActivoTrue(Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Optional<Producto> findByIdAndActivoTrue(Long id);
}
