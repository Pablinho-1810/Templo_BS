package com.templo.templo_BS.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record Categoria(
        Integer idCategoria,
        @NotNull(message = "es obligatorio") @Positive(message = "debe ser un entero positivo") Integer codigoCategoria,
        @NotBlank(message = "es obligatorio") String nombre
) {
}
