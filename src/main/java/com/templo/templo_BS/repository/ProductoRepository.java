package com.templo.templo_BS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.templo.templo_BS.model.Producto;

@Repository
public class ProductoRepository {

    private static final String COLUMNAS =
            "id_producto, nombre, id_categoria, precio_lista, tipo_impuesto";

    private final JdbcTemplate jdbc;

    public ProductoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Producto> MAPEADOR = (rs, fila) -> new Producto(
            rs.getInt("id_producto"),
            rs.getString("nombre"),
            rs.getInt("id_categoria"),
            rs.getBigDecimal("precio_lista"),
            rs.getString("tipo_impuesto"));

    /** Si idCategoria es null devuelve todos; si no, solo los de esa categoría. */
    public List<Producto> listar(Integer idCategoria) {
        if (idCategoria == null) {
            return jdbc.query("SELECT " + COLUMNAS + " FROM producto ORDER BY id_producto", MAPEADOR);
        }
        return jdbc.query(
                "SELECT " + COLUMNAS + " FROM producto WHERE id_categoria = ? ORDER BY id_producto",
                MAPEADOR, idCategoria);
    }

    public Optional<Producto> buscarPorId(int id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM producto WHERE id_producto = ?", MAPEADOR, id)
                .stream().findFirst();
    }

    public Producto crear(Producto p) {
        Integer idNuevo = jdbc.queryForObject(
                "INSERT INTO producto (nombre, id_categoria, precio_lista, tipo_impuesto) "
                        + "VALUES (?, ?, ?, ?) RETURNING id_producto",
                Integer.class, p.nombre(), p.idCategoria(), p.precioLista(), p.tipoImpuesto());
        return new Producto(idNuevo, p.nombre(), p.idCategoria(), p.precioLista(), p.tipoImpuesto());
    }

    public int actualizar(int id, Producto p) {
        return jdbc.update(
                "UPDATE producto SET nombre = ?, id_categoria = ?, precio_lista = ?, tipo_impuesto = ? "
                        + "WHERE id_producto = ?",
                p.nombre(), p.idCategoria(), p.precioLista(), p.tipoImpuesto(), id);
    }

    public int eliminar(int id) {
        return jdbc.update("DELETE FROM producto WHERE id_producto = ?", id);
    }
}