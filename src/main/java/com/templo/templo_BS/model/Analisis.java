package com.templo.templo_BS.model;

import java.math.BigDecimal;

public final class Analisis {

    private Analisis() {}

    public record VentaDia(int diaNumero, String dia, long facturas,
                           long lineas, long unidades, BigDecimal valorVendido) {}

    public record VentaHora(int hora, long facturas, long lineas,
                            long unidades, BigDecimal valorVendido) {}

    public record ProductoTop(String producto, long unidades,
                              long facturas, BigDecimal valorVendido) {}

    public record ParCategorias(String categoriaA, String categoriaB,
                                long facturasJuntas) {}

    public record LineasPorDia(int diaNumero, String dia, long facturas,
                               BigDecimal lineasPromedio) {}

    public record LineasPorMesa(String mesa, long facturas,
                                BigDecimal lineasPromedio) {}
}