package com.ayrton.inventario.inventario.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MovimientoStockRequest(
        @NotNull(message = "Las unidades son obligatorias")
        @Positive(message = "Las unidades deben ser mayores a cero")
        Integer unidades
) {}
