package com.example.reparatec2.services;

import com.example.reparatec2.dto.DonacionRequest;
import com.example.reparatec2.dto.DonacionResponse;
import com.example.reparatec2.dto.DonadorRequest;
import com.example.reparatec2.dto.DonadorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DonacionService {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<DonadorResponse> donadorRowMapper = (rs, rowNum) -> {
        int idDonador = rs.getInt("id_donador");
        return new DonadorResponse(
                idDonador,
                idDonador,
                rs.getString("tipo_donador"),
                rs.getString("direccion"),
                "Activo"
        );
    };

    private final RowMapper<DonacionResponse> donacionRowMapper = (rs, rowNum) -> {
        int idDon = rs.getInt("id_donacion");
        Integer idDonador = rs.getObject("id_donador", Integer.class);
        Date fechaSql = rs.getDate("fecha_donacion");
        LocalDate fecha = fechaSql != null ? fechaSql.toLocalDate() : null;

        return new DonacionResponse(
                idDon,
                idDon,
                fecha,
                rs.getString("tipo_entrega"),
                rs.getString("observaciones"),
                rs.getString("estado"),
                idDonador,
                rs.getString("tipo_donador")
        );
    };

    public DonacionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<DonadorResponse> findAllDonadores() {
        String sql = """
                SELECT id_donador, tipo_donador, direccion
                FROM donadores
                ORDER BY id_donador ASC
                """;
        return jdbcTemplate.query(sql, donadorRowMapper);
    }

    public DonadorResponse createDonador(DonadorRequest req) {
        if (req == null || req.getTipo_donador() == null || req.getTipo_donador().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo de donador es obligatorio");
        }

        String tipoDonador = req.getTipo_donador().trim();
        String direccion = (req.getDireccion() == null || req.getDireccion().isBlank())
                ? null
                : req.getDireccion().trim();

        String sql = """
                INSERT INTO donadores (tipo_donador, direccion)
                VALUES (?, ?)
                RETURNING id_donador
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                tipoDonador,
                direccion
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar el donador");
        }

        String consultaSql = """
                SELECT id_donador, tipo_donador, direccion
                FROM donadores
                WHERE id_donador = ?
                """;

        return jdbcTemplate.query(consultaSql, donadorRowMapper, idGenerado)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo consultar el donador creado"));
    }

    public List<DonacionResponse> findAll() {
        String sql = """
                SELECT d.id_donacion,
                       d.fecha_donacion,
                       d.tipo_entrega,
                       d.observaciones,
                       d.estado,
                       d.id_donador,
                       don.tipo_donador
                FROM donaciones d
                LEFT JOIN donadores don ON d.id_donador = don.id_donador
                ORDER BY d.id_donacion DESC
                """;
        return jdbcTemplate.query(sql, donacionRowMapper);
    }

    public Optional<DonacionResponse> findById(int id) {
        String sql = """
                SELECT d.id_donacion,
                       d.fecha_donacion,
                       d.tipo_entrega,
                       d.observaciones,
                       d.estado,
                       d.id_donador,
                       don.tipo_donador
                FROM donaciones d
                LEFT JOIN donadores don ON d.id_donador = don.id_donador
                WHERE d.id_donacion = ?
                """;
        return jdbcTemplate.query(sql, donacionRowMapper, id).stream().findFirst();
    }

    public DonacionResponse create(DonacionRequest req) {
        validarDonador(req.getId_donador());

        String estado = (req.getEstado() == null || req.getEstado().isBlank())
                ? "Pendiente"
                : req.getEstado().trim();
        String observaciones = (req.getObservaciones() == null || req.getObservaciones().isBlank())
                ? null
                : req.getObservaciones().trim();

        String sql = """
                INSERT INTO donaciones (fecha_donacion, tipo_entrega, observaciones, estado, id_donador)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_donacion
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Date.valueOf(req.getFecha_donacion()),
                req.getTipo_entrega().trim(),
                observaciones,
                estado,
                req.getId_donador()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la donación");
        }

        return findById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo consultar la donación creada"));
    }

    public DonacionResponse update(int id, DonacionRequest req) {
        findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donación no encontrada"));
        validarDonador(req.getId_donador());

        String estado = (req.getEstado() == null || req.getEstado().isBlank())
                ? "Pendiente"
                : req.getEstado().trim();
        String observaciones = (req.getObservaciones() == null || req.getObservaciones().isBlank())
                ? null
                : req.getObservaciones().trim();

        String sql = """
                UPDATE donaciones
                SET fecha_donacion = ?,
                    tipo_entrega = ?,
                    observaciones = ?,
                    estado = ?,
                    id_donador = ?
                WHERE id_donacion = ?
                """;

        jdbcTemplate.update(
                sql,
                Date.valueOf(req.getFecha_donacion()),
                req.getTipo_entrega().trim(),
                observaciones,
                estado,
                req.getId_donador(),
                id
        );

        return findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donación no encontrada"));
    }

    public void delete(int id) {
        int filas = jdbcTemplate.update("DELETE FROM donaciones WHERE id_donacion = ?", id);
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Donación no encontrada");
        }
    }

    private void validarDonador(Integer idDonador) {
        if (idDonador == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El donador es obligatorio");
        }
        Integer existe = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM donadores WHERE id_donador = ?",
                Integer.class,
                idDonador
        );
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El donador especificado no existe");
        }
    }
}
