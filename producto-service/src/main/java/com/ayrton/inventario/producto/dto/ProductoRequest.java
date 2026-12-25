package com.ayrton.inventario.producto.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank @Size(max = 30) String sku,
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 500) String descripcion,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @NotBlank @Size(max = 20) String unidadMedida,
        @NotNull Long categoriaId
) {}
