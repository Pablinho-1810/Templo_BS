package com.templo.templo_BS.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TotalFactura(
        Integer idFactura,
        String numeroFactura,
        LocalDateTime fechaHora,
        Long lineas,
        BigDecimal total
) {
}
