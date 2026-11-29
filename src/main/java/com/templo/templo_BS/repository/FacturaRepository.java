package com.templo.templo_BS.repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.templo.templo_BS.model.DetalleFactura;
import com.templo.templo_BS.model.Factura;

@Repository
public class FacturaRepository {

    private final JdbcTemplate jdbc;

    public FacturaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Cabecera sin líneas (lineas = null)
    private static final RowMapper<Factura> MAPEADOR_CABECERA = (rs, fila) -> new Factura(
            rs.getInt("id_factura"),
            rs.getString("numero_factura"),
            rs.getTimestamp("fecha_hora").toLocalDateTime(),
            rs.getInt("id_mesa"),
            null);

    private static final RowMapper<DetalleFactura> MAPEADOR_LINEA = (rs, fila) -> new DetalleFactura(
            rs.getInt("id_detalle"),
            rs.getInt("id_producto"),
            rs.getInt("cantidad"),
            rs.getBigDecimal("precio_unitario"),
            rs.getBigDecimal("valor_descuento"));

    public List<Factura> listar(int limite, int desplazamiento) {
        return jdbc.query(
                "SELECT id_factura, numero_factura, fecha_hora, id_mesa FROM factura "
                        + "ORDER BY fecha_hora DESC, id_factura DESC LIMIT ? OFFSET ?",
                MAPEADOR_CABECERA, limite, desplazamiento);
    }

    public Optional<Factura> buscarPorId(int id) {
        Optional<Factura> cabecera = jdbc.query(
                "SELECT id_factura, numero_factura, fecha_hora, id_mesa FROM factura WHERE id_factura = ?",
                MAPEADOR_CABECERA, id).stream().findFirst();
        return cabecera.map(f -> new Factura(
                f.idFactura(), f.numeroFactura(), f.fechaHora(), f.idMesa(), lineasDe(id)));
    }

    private List<DetalleFactura> lineasDe(int idFactura) {
        return jdbc.query(
                "SELECT id_detalle, id_producto, cantidad, precio_unitario, valor_descuento "
                        + "FROM detalle_factura WHERE id_factura = ? ORDER BY id_detalle",
                MAPEADOR_LINEA, idFactura);
    }

    @Transactional
    public Factura crear(Factura f) {
        Integer idNuevo = jdbc.queryForObject(
                "INSERT INTO factura (numero_factura, fecha_hora, id_mesa) VALUES (?, ?, ?) "
                        + "RETURNING id_factura",
                Integer.class, f.numeroFactura(), Timestamp.valueOf(f.fechaHora()), f.idMesa());
        insertarLineas(idNuevo, f.lineas());
        return buscarPorId(idNuevo).orElseThrow();
    }

    /** Actualiza la cabecera y reemplaza todas las líneas. Devuelve false si la factura no existe. */
    @Transactional
    public boolean reemplazar(int id, Factura f) {
        int filas = jdbc.update(
                "UPDATE factura SET numero_factura = ?, fecha_hora = ?, id_mesa = ? WHERE id_factura = ?",
                f.numeroFactura(), Timestamp.valueOf(f.fechaHora()), f.idMesa(), id);
        if (filas == 0) {
            return false;
        }
        jdbc.update("DELETE FROM detalle_factura WHERE id_factura = ?", id);
        insertarLineas(id, f.lineas());
        return true;
    }

    /** Borra primero las líneas y luego la cabecera. Devuelve false si la factura no existe. */
    @Transactional
    public boolean eliminar(int id) {
        jdbc.update("DELETE FROM detalle_factura WHERE id_factura = ?", id);
        return jdbc.update("DELETE FROM factura WHERE id_factura = ?", id) > 0;
    }

    private void insertarLineas(int idFactura, List<DetalleFactura> lineas) {
        jdbc.batchUpdate(
                "INSERT INTO detalle_factura "
                        + "(id_factura, id_producto, cantidad, precio_unitario, valor_descuento) "
                        + "VALUES (?, ?, ?, ?, ?)",
                lineas, lineas.size(),
                (ps, l) -> {
                    ps.setInt(1, idFactura);
                    ps.setInt(2, l.idProducto());
                    ps.setInt(3, l.cantidad());
                    ps.setBigDecimal(4, l.precioUnitario());
                    ps.setBigDecimal(5, l.valorDescuento() == null ? BigDecimal.ZERO : l.valorDescuento());
                });
    }
}