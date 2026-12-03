package com.example.reparatec2.services;

import com.example.reparatec2.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AsignacionService {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SolicitudResponse> solicitudRowMapper = (rs, rowNum) -> {
        int idSol = rs.getInt("id_solicitud");
        Integer idBen = rs.getObject("id_beneficiario", Integer.class);
        Date fechaSql = rs.getDate("fecha_solicitud");
        LocalDate fecha = fechaSql != null ? fechaSql.toLocalDate() : null;

        String institucion = rs.getString("institucion");
        String tipoBen = rs.getString("tipo_beneficiario");
        String benNombre = (institucion != null && !institucion.isBlank())
                ? institucion + (tipoBen != null && !tipoBen.isBlank() ? " (" + tipoBen + ")" : "")
                : (idBen != null ? "Beneficiario #" + idBen : "N/D");

        return new SolicitudResponse(
                idSol,
                idSol,
                idBen,
                benNombre,
                fecha,
                rs.getString("motivo"),
                rs.getString("uso_destinado"),
                rs.getString("prioridad"),
                rs.getString("estado"),
                rs.getString("observaciones")
        );
    };

    private final RowMapper<AsignacionResponse> asignacionRowMapper = (rs, rowNum) -> {
        int idAsig = rs.getInt("id_asignacion");
        Integer idSol = rs.getObject("id_solicitud", Integer.class);
        Integer idEq = rs.getObject("id_equipo", Integer.class);
        Date fProgSql = rs.getDate("fecha_programada");
        Date fEntSql = rs.getDate("fecha_entrega");

        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        String eqNombre = (marca != null || modelo != null)
                ? ((marca != null ? marca : "") + " " + (modelo != null ? modelo : "")).trim()
                : (idEq != null ? "Equipo #" + idEq : "N/D");

        String institucion = rs.getString("institucion");
        String benNombre = (institucion != null && !institucion.isBlank())
                ? institucion
                : (idSol != null ? "Solicitud #" + idSol : "N/D");

        return new AsignacionResponse(
                idAsig,
                idAsig,
                idSol,
                benNombre,
                idEq,
                rs.getString("codigo_inventario"),
                eqNombre,
                rs.getString("estado_equipo"),
                fProgSql != null ? fProgSql.toLocalDate() : null,
                fEntSql != null ? fEntSql.toLocalDate() : null,
                rs.getString("condiciones_entrega"),
                rs.getString("recomendaciones"),
                rs.getString("estado")
        );
    };

    private final RowMapper<HistorialEquipoResponse> historialRowMapper = (rs, rowNum) -> {
        int idHist = rs.getInt("id_historial");
        int idEq = rs.getInt("id_equipo");
        Timestamp ts = rs.getTimestamp("fecha_movimiento");
        LocalDateTime fechaMov = ts != null ? ts.toLocalDateTime() : null;

        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        String eqNombre = (marca != null || modelo != null)
                ? ((marca != null ? marca : "") + " " + (modelo != null ? modelo : "")).trim()
                : "Equipo #" + idEq;

        return new HistorialEquipoResponse(
                idHist,
                idHist,
                fechaMov,
                rs.getString("tipo_movimiento"),
                rs.getString("descripcion"),
                rs.getString("ubicacion_anterior"),
                rs.getString("ubicacion_nueva"),
                rs.getObject("id_asignacion", Integer.class),
                idEq,
                rs.getString("codigo_inventario"),
                eqNombre
        );
    };

    public AsignacionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SolicitudResponse> findAllSolicitudes() {
        String sql = """
                SELECT s.id_solicitud,
                       s.fecha_solicitud,
                       s.motivo,
                       s.uso_destinado,
                       s.prioridad,
                       s.estado,
                       s.observaciones,
                       s.id_beneficiario,
                       b.institucion,
                       b.tipo_beneficiario
                FROM solicitudes s
                LEFT JOIN beneficiarios b ON s.id_beneficiario = b.id_beneficiario
                ORDER BY s.id_solicitud DESC
                """;
        return jdbcTemplate.query(sql, solicitudRowMapper);
    }

    public Optional<SolicitudResponse> findSolicitudById(int id) {
        String sql = """
                SELECT s.id_solicitud,
                       s.fecha_solicitud,
                       s.motivo,
                       s.uso_destinado,
                       s.prioridad,
                       s.estado,
                       s.observaciones,
                       s.id_beneficiario,
                       b.institucion,
                       b.tipo_beneficiario
                FROM solicitudes s
                LEFT JOIN beneficiarios b ON s.id_beneficiario = b.id_beneficiario
                WHERE s.id_solicitud = ?
                """;
        return jdbcTemplate.query(sql, solicitudRowMapper, id).stream().findFirst();
    }

    public SolicitudResponse createSolicitud(SolicitudRequest req) {
        validarBeneficiario(req.getID_Beneficiario());

        String sql = """
                INSERT INTO solicitudes (
                    fecha_solicitud, motivo, uso_destinado,
                    prioridad, estado, observaciones, id_beneficiario
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id_solicitud
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Date.valueOf(req.getFecha_solicitud()),
                req.getMotivo().trim(),
                req.getUso_destinado().trim(),
                req.getPrioridad().trim(),
                req.getEstado().trim(),
                textoOpcional(req.getObservaciones()),
                req.getID_Beneficiario()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la solicitud");
        }

        return findSolicitudById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la solicitud"));
    }

    public List<AsignacionResponse> findAllAsignaciones() {
        String sql = """
                SELECT a.id_asignacion,
                       a.fecha_programada,
                       a.fecha_entrega,
                       a.condiciones_entrega,
                       a.recomendaciones,
                       a.estado,
                       a.id_solicitud,
                       a.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo,
                       e.estado_equipo,
                       b.institucion
                FROM asignaciones a
                LEFT JOIN equipos e ON a.id_equipo = e.id_equipo
                LEFT JOIN solicitudes s ON a.id_solicitud = s.id_solicitud
                LEFT JOIN beneficiarios b ON s.id_beneficiario = b.id_beneficiario
                ORDER BY a.id_asignacion DESC
                """;
        return jdbcTemplate.query(sql, asignacionRowMapper);
    }

    public Optional<AsignacionResponse> findAsignacionById(int id) {
        String sql = """
                SELECT a.id_asignacion,
                       a.fecha_programada,
                       a.fecha_entrega,
                       a.condiciones_entrega,
                       a.recomendaciones,
                       a.estado,
                       a.id_solicitud,
                       a.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo,
                       e.estado_equipo,
                       b.institucion
                FROM asignaciones a
                LEFT JOIN equipos e ON a.id_equipo = e.id_equipo
                LEFT JOIN solicitudes s ON a.id_solicitud = s.id_solicitud
                LEFT JOIN beneficiarios b ON s.id_beneficiario = b.id_beneficiario
                WHERE a.id_asignacion = ?
                """;
        return jdbcTemplate.query(sql, asignacionRowMapper, id).stream().findFirst();
    }

    @Transactional
    public AsignacionResponse createAsignacion(AsignacionRequest req) {
        validarSolicitud(req.getID_Solicitud());
        validarEquipo(req.getID_Equipo());

        String estadoAnteriorEq = jdbcTemplate.queryForObject(
                "SELECT estado_equipo FROM equipos WHERE id_equipo = ?",
                String.class,
                req.getID_Equipo()
        );

        Date fEntrega = req.getFecha_entrega() != null ? Date.valueOf(req.getFecha_entrega()) : null;
        String estadoAsig = req.getEstado().trim();

        String sql = """
                INSERT INTO asignaciones (
                    fecha_programada, fecha_entrega, condiciones_entrega,
                    recomendaciones, estado, id_solicitud, id_equipo
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id_asignacion
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Date.valueOf(req.getFecha_programada()),
                fEntrega,
                req.getCondiciones_entrega().trim(),
                textoOpcional(req.getRecomendaciones()),
                estadoAsig,
                req.getID_Solicitud(),
                req.getID_Equipo()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la asignación");
        }

        boolean seEntrego = "Entregada".equalsIgnoreCase(estadoAsig) || fEntrega != null;
        if (seEntrego) {
            jdbcTemplate.update(
                    "UPDATE equipos SET estado_equipo = 'Asignado' WHERE id_equipo = ?",
                    req.getID_Equipo()
            );

            String institucion = jdbcTemplate.queryForObject(
                    """
                    SELECT COALESCE(b.institucion, 'Beneficiario')
                    FROM solicitudes s
                    LEFT JOIN beneficiarios b ON s.id_beneficiario = b.id_beneficiario
                    WHERE s.id_solicitud = ?
                    """,
                    String.class,
                    req.getID_Solicitud()
            );

            jdbcTemplate.update(
                    """
                    INSERT INTO historial_equipos (
                        fecha_movimiento, tipo_movimiento, descripcion,
                        ubicacion_anterior, ubicacion_nueva, id_asignacion, id_equipo
                    )
                    VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?, ?, ?)
                    """,
                    "Entrega",
                    "Asignación #" + idGenerado + " vinculada a Solicitud #" + req.getID_Solicitud(),
                    estadoAnteriorEq != null ? estadoAnteriorEq : "Taller / Almacén",
                    "Asignado a " + (institucion != null ? institucion : "Beneficiario"),
                    idGenerado,
                    req.getID_Equipo()
            );
        }

        return findAsignacionById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la asignación"));
    }

    public List<HistorialEquipoResponse> findAllHistorial() {
        String sql = """
                SELECT h.id_historial,
                       h.fecha_movimiento,
                       h.tipo_movimiento,
                       h.descripcion,
                       h.ubicacion_anterior,
                       h.ubicacion_nueva,
                       h.id_asignacion,
                       h.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo
                FROM historial_equipos h
                LEFT JOIN equipos e ON h.id_equipo = e.id_equipo
                ORDER BY h.fecha_movimiento DESC, h.id_historial DESC
                """;
        return jdbcTemplate.query(sql, historialRowMapper);
    }

    private void validarBeneficiario(Integer idBen) {
        if (idBen == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El beneficiario es obligatorio");
        }
        Integer existe = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM beneficiarios WHERE id_beneficiario = ?",
                Integer.class,
                idBen
        );
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El beneficiario especificado no existe");
        }
    }

    private void validarSolicitud(Integer idSol) {
        if (idSol == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud es obligatoria");
        }
        Integer existe = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM solicitudes WHERE id_solicitud = ?",
                Integer.class,
                idSol
        );
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud especificada no existe");
        }
    }

    private void validarEquipo(Integer idEquipo) {
        if (idEquipo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo es obligatorio");
        }
        Integer existe = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM equipos WHERE id_equipo = ?",
                Integer.class,
                idEquipo
        );
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo especificado no existe");
        }
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return valor.trim();
    }
}
