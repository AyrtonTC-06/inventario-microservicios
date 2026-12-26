package com.ayrton.inventario.movimiento.repository;

import com.ayrton.inventario.movimiento.entity.Movimiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    Page<Movimiento> findByProductoId(Long productoId, Pageable pageable);
}
