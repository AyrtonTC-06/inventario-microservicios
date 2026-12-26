package com.ayrton.inventario.movimiento.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento",
        indexes = @Index(name = "idx_movimiento_producto", columnList = "producto_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private int cantidad;

    @Column(length = 255)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoMovimiento estado;

    @Column(name = "detalle_error", length = 500)
    private String detalleError;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    public Movimiento(Long productoId, TipoMovimiento tipo, int cantidad, String motivo) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        this.productoId = productoId;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.motivo = motivo;
        this.estado = EstadoMovimiento.PENDIENTE;
    }

    public void completar() {
        validarPendiente();
        this.estado = EstadoMovimiento.COMPLETADO;
    }

    public void fallar(String detalle) {
        validarPendiente();
        this.estado = EstadoMovimiento.FALLIDO;
        this.detalleError = detalle;
    }

    private void validarPendiente() {
        if (this.estado != EstadoMovimiento.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo un movimiento PENDIENTE puede cambiar de estado (actual: " + estado + ")");
        }
    }
}
