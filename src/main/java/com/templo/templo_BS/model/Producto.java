package com.templo.templo_BS.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

public record Producto(
        Integer idProducto,
        @NotBlank(message = "es obligatorio") String nombre,
        @NotNull(message = "es obligatorio") Integer idCategoria,
        @NotNull(message = "es obligatorio") @PositiveOrZero(message = "no puede ser negativo") BigDecimal precioLista,
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "INC|IVA|NINGUNO", message = "debe ser INC, IVA o NINGUNO") String tipoImpuesto
) {
}