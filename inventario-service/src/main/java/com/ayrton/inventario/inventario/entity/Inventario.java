package com.ayrton.inventario.inventario.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.ayrton.inventario.inventario.exception.StockInsuficienteException;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventario")
@Getter
@NoArgsConstructor
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "producto_id", nullable = false, unique = true)
    private Long productoId;

    @Column(nullable = false)
    private int cantidad = 0;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo = 0;

    @Version
    private Long version;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public Inventario(Long productoId, int cantidadInicial, int stockMinimo) {
        if (cantidadInicial < 0 || stockMinimo < 0) {
            throw new IllegalArgumentException("La cantidad y el stock mínimo no pueden ser negativos");
        }
        this.productoId = productoId;
        this.cantidad = cantidadInicial;
        this.stockMinimo = stockMinimo;
    }

    public void aumentar(int unidades) {
        validarPositivo(unidades);
        this.cantidad += unidades;
    }

    public void disminuir(int unidades) {
        validarPositivo(unidades);
        if (unidades > this.cantidad) {
            throw new StockInsuficienteException(productoId, this.cantidad, unidades);
        }
        this.cantidad -= unidades;
    }

    public void actualizarStockMinimo(int nuevoMinimo) {
        if (nuevoMinimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        this.stockMinimo = nuevoMinimo;
    }

    public boolean estaBajoMinimo() {
        return this.cantidad <= this.stockMinimo;
    }

    private void validarPositivo(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("Las unidades deben ser mayores a cero");
        }
    }
}
