package com.ayrton.inventario.inventario.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record InventarioRequest(
        @NotNull(message = "El productoId es obligatorio")
        @Positive(message = "El productoId debe ser positivo")
        Long productoId,

        @NotNull(message = "La cantidad inicial es obligatoria")
        @PositiveOrZero(message = "La cantidad inicial no puede ser negativa")
        Integer cantidadInicial,

        @NotNull(message = "El stock mínimo es obligatorio")
        @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
        Integer stockMinimo
) {}
