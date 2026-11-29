package com.templo.templo_BS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.templo.templo_BS.model.ParProductos;
import com.templo.templo_BS.model.TotalFactura;

@Repository
public class VistaRepository {

    private final JdbcTemplate jdbc;

    public VistaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<TotalFactura> MAPEADOR_TOTAL = (rs, fila) -> new TotalFactura(
            rs.getInt("id_factura"),
            rs.getString("numero_factura"),
            rs.getTimestamp("fecha_hora").toLocalDateTime(),
            rs.getLong("lineas"),
            rs.getBigDecimal("total"));

    private static final RowMapper<ParProductos> MAPEADOR_PAR = (rs, fila) -> new ParProductos(
            rs.getString("producto_a"),
            rs.getString("producto_b"),
            rs.getLong("facturas_juntos"));

    public List<TotalFactura> totalesFactura(int limite, int desplazamiento) {
        return jdbc.query(
                "SELECT id_factura, numero_factura, fecha_hora, lineas, total FROM vw_total_factura "
                        + "ORDER BY fecha_hora DESC, id_factura DESC LIMIT ? OFFSET ?",
                MAPEADOR_TOTAL, limite, desplazamiento);
    }

    public Optional<TotalFactura> totalDeFactura(int idFactura) {
        return jdbc.query(
                "SELECT id_factura, numero_factura, fecha_hora, lineas, total FROM vw_total_factura "
                        + "WHERE id_factura = ?",
                MAPEADOR_TOTAL, idFactura).stream().findFirst();
    }

    public List<ParProductos> paresProductos(int limite) {
        return jdbc.query(
                "SELECT producto_a, producto_b, facturas_juntos FROM vw_pares_productos "
                        + "ORDER BY facturas_juntos DESC, producto_a, producto_b LIMIT ?",
                MAPEADOR_PAR, limite);
    }
}