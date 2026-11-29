package com.templo.templo_BS.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record DetalleFactura(
        Integer idDetalle,
        @NotNull(message = "es obligatorio") Integer idProducto,
        @NotNull(message = "es obligatorio") @Positive(message = "debe ser mayor que cero") Integer cantidad,
        @NotNull(message = "es obligatorio") @PositiveOrZero(message = "no puede ser negativo") BigDecimal precioUnitario,
        @PositiveOrZero(message = "no puede ser negativo") BigDecimal valorDescuento
) {
}
