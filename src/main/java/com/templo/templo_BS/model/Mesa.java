package com.templo.templo_BS.model;

import jakarta.validation.constraints.NotBlank;

public record Mesa(
        Integer idMesa,
        @NotBlank(message = "es obligatorio") String nombre
) {
}