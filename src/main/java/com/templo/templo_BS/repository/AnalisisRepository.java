package com.templo.templo_BS.repository;

import com.templo.templo_BS.model.Analisis;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AnalisisRepository {

    private static final String[] DIAS = {
        "", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
    };

    private final JdbcTemplate jdbc;

    public AnalisisRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // (a) P2: ventas por día de la semana
    public List<Analisis.VentaDia> ventasPorDia() {
        String sql = """
            SELECT EXTRACT(ISODOW FROM fecha)::int AS dia_n,
                   COUNT(DISTINCT id_factura)      AS facturas,
                   COUNT(*)                        AS lineas,
                   SUM(cantidad)                   AS unidades,
                   SUM(valor_vendido)              AS valor_vendido
            FROM vw_ventas_linea
            GROUP BY 1
            ORDER BY 1
            """;
        return jdbc.query(sql, (rs, n) -> new Analisis.VentaDia(
            rs.getInt("dia_n"), DIAS[rs.getInt("dia_n")],
            rs.getLong("facturas"), rs.getLong("lineas"),
            rs.getLong("unidades"), rs.getBigDecimal("valor_vendido")));
    }

    // (b) P3: ventas por hora
    public List<Analisis.VentaHora> ventasPorHora() {
        String sql = """
            SELECT hora,
                   COUNT(DISTINCT id_factura) AS facturas,
                   COUNT(*)                   AS lineas,
                   SUM(cantidad)              AS unidades,
                   SUM(valor_vendido)         AS valor_vendido
            FROM vw_ventas_linea
            GROUP BY hora
            ORDER BY hora
            """;
        return jdbc.query(sql, (rs, n) -> new Analisis.VentaHora(
            rs.getInt("hora"), rs.getLong("facturas"), rs.getLong("lineas"),
            rs.getLong("unidades"), rs.getBigDecimal("valor_vendido")));
    }

    // (c) P5: top productos por unidades vendidas
    public List<Analisis.ProductoTop> topProductos(int limite) {
        String sql = """
            SELECT producto,
                   SUM(cantidad)              AS unidades,
                   COUNT(DISTINCT id_factura) AS facturas,
                   SUM(valor_vendido)         AS valor_vendido
            FROM vw_ventas_linea
            GROUP BY producto
            ORDER BY unidades DESC, valor_vendido DESC, producto
            LIMIT ?
            """;
        return jdbc.query(sql, (rs, n) -> new Analisis.ProductoTop(
            rs.getString("producto"), rs.getLong("unidades"),
            rs.getLong("facturas"), rs.getBigDecimal("valor_vendido")), limite);
    }

    // (d) P7: pares de categorías que se compran juntas
    public List<Analisis.ParCategorias> paresCategorias(int limite) {
        String sql = """
            SELECT categoria_a, categoria_b, facturas_juntas
            FROM vw_pares_categorias
            ORDER BY facturas_juntas DESC, categoria_a, categoria_b
            LIMIT ?
            """;
        return jdbc.query(sql, (rs, n) -> new Analisis.ParCategorias(
            rs.getString("categoria_a"), rs.getString("categoria_b"),
            rs.getLong("facturas_juntas")), limite);
    }

    // (e1) P8: líneas promedio por factura, según día de la semana
    public List<Analisis.LineasPorDia> lineasPromedioPorDia() {
        String sql = """
            SELECT EXTRACT(ISODOW FROM f.fecha)::int AS dia_n,
                   COUNT(*)                          AS facturas,
                   ROUND(AVG(f.lineas), 2)           AS promedio
            FROM (SELECT id_factura, MIN(fecha) AS fecha, COUNT(*) AS lineas
                  FROM vw_ventas_linea
                  GROUP BY id_factura) f
            GROUP BY 1
            ORDER BY 1
            """;
        return jdbc.query(sql, (rs, n) -> new Analisis.LineasPorDia(
            rs.getInt("dia_n"), DIAS[rs.getInt("dia_n")],
            rs.getLong("facturas"), rs.getBigDecimal("promedio")));
    }

    // (e2) P9: líneas promedio por factura, según mesa
    public List<Analisis.LineasPorMesa> lineasPromedioPorMesa() {
        String sql = """
            SELECT COALESCE(f.mesa, 'Sin mesa') AS mesa,
                   COUNT(*)                     AS facturas,
                   ROUND(AVG(f.lineas), 2)      AS promedio
            FROM (SELECT id_factura, MIN(mesa) AS mesa, COUNT(*) AS lineas
                  FROM vw_ventas_linea
                  GROUP BY id_factura) f
            GROUP BY 1
            ORDER BY promedio DESC, mesa
            """;
        return jdbc.query(sql, (rs, n) -> new Analisis.LineasPorMesa(
            rs.getString("mesa"), rs.getLong("facturas"),
            rs.getBigDecimal("promedio")));
    }
}