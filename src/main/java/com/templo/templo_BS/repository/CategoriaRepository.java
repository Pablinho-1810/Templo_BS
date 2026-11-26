package com.templo.templo_BS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.templo.templo_BS.model.Categoria;

@Repository
public class CategoriaRepository {

    private final JdbcTemplate jdbc;

    public CategoriaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Convierte cada fila del ResultSet en un objeto Categoria
    private static final RowMapper<Categoria> MAPEADOR = (rs, fila) -> new Categoria(
            rs.getInt("id_categoria"),
            rs.getInt("codigo_categoria"),
            rs.getString("nombre"));

    public List<Categoria> listar() {
        return jdbc.query(
                "SELECT id_categoria, codigo_categoria, nombre FROM categoria ORDER BY id_categoria",
                MAPEADOR);
    }

    public Optional<Categoria> buscarPorId(int id) {
        return jdbc.query(
                "SELECT id_categoria, codigo_categoria, nombre FROM categoria WHERE id_categoria = ?",
                MAPEADOR, id).stream().findFirst();
    }

    public Categoria crear(Categoria c) {
        Integer idNuevo = jdbc.queryForObject(
                "INSERT INTO categoria (codigo_categoria, nombre) VALUES (?, ?) RETURNING id_categoria",
                Integer.class, c.codigoCategoria(), c.nombre());
        return new Categoria(idNuevo, c.codigoCategoria(), c.nombre());
    }

    /** Devuelve filas afectadas: 0 significa que el id no existe. */
    public int actualizar(int id, Categoria c) {
        return jdbc.update(
                "UPDATE categoria SET codigo_categoria = ?, nombre = ? WHERE id_categoria = ?",
                c.codigoCategoria(), c.nombre(), id);
    }

    /** Devuelve filas afectadas: 0 significa que el id no existe. */
    public int eliminar(int id) {
        return jdbc.update("DELETE FROM categoria WHERE id_categoria = ?", id);
    }
}
