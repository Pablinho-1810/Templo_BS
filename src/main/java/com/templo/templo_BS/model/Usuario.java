package com.templo.templo_BS.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record Usuario(
        Integer idUsuario,
        @NotBlank(message = "es obligatorio") String nombreUsuario,
        @NotBlank(message = "es obligatorio") String nombreCompleto,
        @NotBlank(message = "es obligatorio") String rol,
        @NotNull(message = "es obligatorio") Boolean activo
) {
}