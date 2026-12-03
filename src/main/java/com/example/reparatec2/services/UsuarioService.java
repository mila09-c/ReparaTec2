package com.example.reparatec2.services;

import com.example.reparatec2.dto.CreateUsuarioRequest;
import com.example.reparatec2.dto.UsuarioDetalleResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    private final RowMapper<UsuarioDetalleResponse> usuarioRowMapper = (rs, rowNum) -> {
        int id = rs.getInt("id_usuario");
        String nombreUsuario = rs.getString("nombre_usuario");
        String apellido = rs.getString("apellido");
        String nombreCompleto = (nombreUsuario + " " + (apellido != null ? apellido : "")).trim();
        Timestamp ts = rs.getTimestamp("fecha_registro");
        LocalDateTime fechaRegistro = ts != null ? ts.toLocalDateTime() : null;

        return new UsuarioDetalleResponse(
                id,
                nombreUsuario,
                apellido,
                nombreCompleto,
                rs.getString("correo"),
                rs.getString("telefono"),
                fechaRegistro,
                rs.getString("estado"),
                rs.getInt("id_rol"),
                rs.getString("nombre_rol")
        );
    };

    public UsuarioService(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioDetalleResponse> findAll() {
        String sql = """
                SELECT u.id_usuario,
                       u.nombre_usuario,
                       u.apellido,
                       u.correo,
                       u.telefono,
                       u.fecha_registro,
                       u.estado,
                       u.id_rol,
                       r.nombre_rol
                FROM usuarios u
                JOIN roles r ON u.id_rol = r.id_rol
                ORDER BY u.id_usuario ASC
                """;
        return jdbcTemplate.query(sql, usuarioRowMapper);
    }

    public Optional<UsuarioDetalleResponse> findById(int id) {
        String sql = """
                SELECT u.id_usuario,
                       u.nombre_usuario,
                       u.apellido,
                       u.correo,
                       u.telefono,
                       u.fecha_registro,
                       u.estado,
                       u.id_rol,
                       r.nombre_rol
                FROM usuarios u
                JOIN roles r ON u.id_rol = r.id_rol
                WHERE u.id_usuario = ?
                """;
        return jdbcTemplate.query(sql, usuarioRowMapper, id).stream().findFirst();
    }

    public UsuarioDetalleResponse create(CreateUsuarioRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria al crear un usuario");
        }

        String correo = request.getCorreo().trim().toLowerCase();
        Integer existeCorreo = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?)",
                Integer.class,
                correo
        );
        if (existeCorreo != null && existeCorreo > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Integer existeRol = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM roles WHERE id_rol = ?",
                Integer.class,
                request.getId_rol()
        );
        if (existeRol == null || existeRol == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol especificado no existe");
        }

        String nombreUsuario = request.getNombre_usuario().trim();
        String apellido = request.getApellido().trim();
        String telefono = (request.getTelefono() == null || request.getTelefono().isBlank())
                ? null
                : request.getTelefono().trim();
        String estado = (request.getEstado() == null || request.getEstado().isBlank())
                ? "activo"
                : request.getEstado().trim().toLowerCase();
        String hash = passwordEncoder.encode(request.getPassword());

        String insertSql = """
                INSERT INTO usuarios (nombre_usuario, apellido, correo, contrasena_hash, telefono, estado, id_rol)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id_usuario
                """;
        Integer idGenerado = jdbcTemplate.queryForObject(
                insertSql,
                Integer.class,
                nombreUsuario,
                apellido,
                correo,
                hash,
                telefono,
                estado,
                request.getId_rol()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo crear el usuario");
        }

        return findById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo consultar el usuario creado"));
    }

    public UsuarioDetalleResponse update(int id, CreateUsuarioRequest request) {
        findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String correo = request.getCorreo().trim().toLowerCase();
        Integer correoEnUso = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(?) AND id_usuario <> ?",
                Integer.class,
                correo,
                id
        );
        if (correoEnUso != null && correoEnUso > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está en uso por otro usuario");
        }

        Integer existeRol = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM roles WHERE id_rol = ?",
                Integer.class,
                request.getId_rol()
        );
        if (existeRol == null || existeRol == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol especificado no existe");
        }

        String nombreUsuario = request.getNombre_usuario().trim();
        String apellido = request.getApellido().trim();
        String telefono = (request.getTelefono() == null || request.getTelefono().isBlank())
                ? null
                : request.getTelefono().trim();
        String estado = (request.getEstado() == null || request.getEstado().isBlank())
                ? "activo"
                : request.getEstado().trim().toLowerCase();

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            String hash = passwordEncoder.encode(request.getPassword());
            String updateConPassSql = """
                    UPDATE usuarios
                    SET nombre_usuario = ?,
                        apellido = ?,
                        correo = ?,
                        telefono = ?,
                        estado = ?,
                        id_rol = ?,
                        contrasena_hash = ?
                    WHERE id_usuario = ?
                    """;
            jdbcTemplate.update(
                    updateConPassSql,
                    nombreUsuario,
                    apellido,
                    correo,
                    telefono,
                    estado,
                    request.getId_rol(),
                    hash,
                    id
            );
        } else {
            String updateSinPassSql = """
                    UPDATE usuarios
                    SET nombre_usuario = ?,
                        apellido = ?,
                        correo = ?,
                        telefono = ?,
                        estado = ?,
                        id_rol = ?
                    WHERE id_usuario = ?
                    """;
            jdbcTemplate.update(
                    updateSinPassSql,
                    nombreUsuario,
                    apellido,
                    correo,
                    telefono,
                    estado,
                    request.getId_rol(),
                    id
            );
        }

        return findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
