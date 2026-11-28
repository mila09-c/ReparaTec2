package com.example.reparatec2.repositories;

import com.example.reparatec2.models.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Usuario> rowMapper = (rs, rowNum) -> new Usuario(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("correo"),
            rs.getString("contrasena_hash"),
            rs.getString("estado"),
            rs.getString("rol")
    );

    public UsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, correo);
        return count != null && count > 0;
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        String sql = """
                SELECT u.id_usuario AS id,
                       u.nombre_usuario AS nombre,
                       u.correo,
                       u.contrasena_hash,
                       u.estado,
                       r.nombre_rol AS rol
                FROM usuarios u
                JOIN roles r ON u.id_rol = r.id_rol
                WHERE LOWER(u.correo) = LOWER(?)
                """;
        return jdbcTemplate.query(sql, rowMapper, correo).stream().findFirst();
    }

    public Optional<Usuario> buscarPorId(int id) {
        String sql = """
                SELECT u.id_usuario AS id,
                       u.nombre_usuario AS nombre,
                       u.correo,
                       u.contrasena_hash,
                       u.estado,
                       r.nombre_rol AS rol
                FROM usuarios u
                JOIN roles r ON u.id_rol = r.id_rol
                WHERE u.id_usuario = ?
                """;
        return jdbcTemplate.query(sql, rowMapper, id).stream().findFirst();
    }

    public int crear(String nombre, String correo, String contrasenaHash, String nombreRol) {
        String sql = """
                INSERT INTO usuarios (nombre_usuario, apellido, correo, contrasena_hash, id_rol)
                VALUES (?, '', ?, ?, (SELECT id_rol FROM roles WHERE nombre_rol = ?))
                RETURNING id_usuario
                """;
        Integer idGenerado = jdbcTemplate.queryForObject(sql, Integer.class, nombre, correo, contrasenaHash, nombreRol);
        if (idGenerado == null) {
            throw new IllegalStateException("No se pudo obtener el id generado del usuario");
        }
        return idGenerado;
    }
}