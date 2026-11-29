package com.templo.templo_BS.repository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.templo.templo_BS.model.Producto;

@Repository
public class ConsultaRepository {

    private final JdbcTemplate jdbc;

    public ConsultaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Producto> MAPEADOR = (rs, fila) -> new Producto(
            rs.getInt("id_producto"),
            rs.getString("nombre"),
            rs.getInt("id_categoria"),
            rs.getBigDecimal("precio_lista"),
            rs.getString("tipo_impuesto"));

    /** Subconsulta escalar (no correlacionada): el promedio se calcula una sola vez. */
    public List<Producto> productosSobreElPromedio() {
        return jdbc.query(
                "SELECT id_producto, nombre, id_categoria, precio_lista, tipo_impuesto FROM producto "
                        + "WHERE precio_lista > (SELECT AVG(precio_lista) FROM producto) "
                        + "ORDER BY precio_lista DESC, id_producto",
                MAPEADOR);
    }

    /** Subconsulta correlacionada: NOT EXISTS se evalúa por cada producto. Rango [desde, hasta]. */
    public List<Producto> productosSinVentas(LocalDate desde, LocalDate hasta) {
        return jdbc.query(
                "SELECT p.id_producto, p.nombre, p.id_categoria, p.precio_lista, p.tipo_impuesto "
                        + "FROM producto p "
                        + "WHERE NOT EXISTS ("
                        + "  SELECT 1 FROM detalle_factura d "
                        + "  JOIN factura f ON f.id_factura = d.id_factura "
                        + "  WHERE d.id_producto = p.id_producto "
                        + "    AND f.fecha_hora >= ? AND f.fecha_hora < ?) "
                        + "ORDER BY p.id_producto",
                MAPEADOR,
                Timestamp.valueOf(desde.atStartOfDay()),
                Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
    }
}