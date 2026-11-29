package com.templo.templo_BS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.templo.templo_BS.model.Mesa;

@Repository
public class MesaRepository {

    private final JdbcTemplate jdbc;

    public MesaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Mesa> MAPEADOR = (rs, fila) -> new Mesa(
            rs.getInt("id_mesa"),
            rs.getString("nombre"));

    public List<Mesa> listar() {
        return jdbc.query("SELECT id_mesa, nombre FROM mesa ORDER BY id_mesa", MAPEADOR);
    }

    public Optional<Mesa> buscarPorId(int id) {
        return jdbc.query("SELECT id_mesa, nombre FROM mesa WHERE id_mesa = ?", MAPEADOR, id)
                .stream().findFirst();
    }

    public Mesa crear(Mesa m) {
        Integer idNuevo = jdbc.queryForObject(
                "INSERT INTO mesa (nombre) VALUES (?) RETURNING id_mesa",
                Integer.class, m.nombre());
        return new Mesa(idNuevo, m.nombre());
    }

    public int actualizar(int id, Mesa m) {
        return jdbc.update("UPDATE mesa SET nombre = ? WHERE id_mesa = ?", m.nombre(), id);
    }

    public int eliminar(int id) {
        return jdbc.update("DELETE FROM mesa WHERE id_mesa = ?", id);
    }
}