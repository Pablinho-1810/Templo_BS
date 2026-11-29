package com.templo.templo_BS.model;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// NON_NULL: en el listado las líneas van en null y no aparecen en el JSON
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Factura(
        Integer idFactura,
        @NotBlank(message = "es obligatorio") String numeroFactura,
        @NotNull(message = "es obligatorio") LocalDateTime fechaHora,
        @NotNull(message = "es obligatorio") Integer idMesa,
        @NotEmpty(message = "debe tener al menos una línea (RN-12)") @Valid List<DetalleFactura> lineas
) {
}