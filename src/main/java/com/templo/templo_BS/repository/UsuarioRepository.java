package com.templo.templo_BS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.templo.templo_BS.model.Usuario;

@Repository
public class UsuarioRepository {

    private static final String COLUMNAS = "id_usuario, nombre_usuario, nombre_completo, rol, activo";

    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Usuario> MAPEADOR = (rs, fila) -> new Usuario(
            rs.getInt("id_usuario"),
            rs.getString("nombre_usuario"),
            rs.getString("nombre_completo"),
            rs.getString("rol"),
            rs.getBoolean("activo"));

    public List<Usuario> listar() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM usuario ORDER BY id_usuario", MAPEADOR);
    }

    public Optional<Usuario> buscarPorId(int id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM usuario WHERE id_usuario = ?", MAPEADOR, id)
                .stream().findFirst();
    }

    public Usuario crear(Usuario u) {
        Integer idNuevo = jdbc.queryForObject(
                "INSERT INTO usuario (nombre_usuario, nombre_completo, rol, activo) "
                        + "VALUES (?, ?, ?, ?) RETURNING id_usuario",
                Integer.class, u.nombreUsuario(), u.nombreCompleto(), u.rol(), u.activo());
        return new Usuario(idNuevo, u.nombreUsuario(), u.nombreCompleto(), u.rol(), u.activo());
    }

    public int actualizar(int id, Usuario u) {
        return jdbc.update(
                "UPDATE usuario SET nombre_usuario = ?, nombre_completo = ?, rol = ?, activo = ? "
                        + "WHERE id_usuario = ?",
                u.nombreUsuario(), u.nombreCompleto(), u.rol(), u.activo(), id);
    }

    public int eliminar(int id) {
        return jdbc.update("DELETE FROM usuario WHERE id_usuario = ?", id);
    }
}