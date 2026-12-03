package com.example.reparatec2.services;

import com.example.reparatec2.dto.BeneficiarioRequest;
import com.example.reparatec2.dto.BeneficiarioResponse;
import com.example.reparatec2.dto.EvaluacionRequest;
import com.example.reparatec2.dto.EvaluacionResponse;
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
public class BeneficiarioService {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<BeneficiarioResponse> beneficiarioRowMapper = (rs, rowNum) -> {
        int idBen = rs.getInt("id_beneficiario");
        return new BeneficiarioResponse(
                idBen,
                idBen,
                rs.getString("tipo_beneficiario"),
                rs.getString("institucion"),
                rs.getString("necesidad_tecnologica")
        );
    };

    private final RowMapper<EvaluacionResponse> evaluacionRowMapper = (rs, rowNum) -> {
        int idEval = rs.getInt("id_evaluacion");
        Integer idBen = rs.getObject("id_beneficiario", Integer.class);
        Date fechaSql = rs.getDate("fecha_evaluacion");
        LocalDate fecha = fechaSql != null ? fechaSql.toLocalDate() : null;

        String institucion = rs.getString("institucion");
        String tipoBen = rs.getString("tipo_beneficiario");
        String benNombre = (institucion != null && !institucion.isBlank())
                ? institucion + (tipoBen != null && !tipoBen.isBlank() ? " (" + tipoBen + ")" : "")
                : (idBen != null ? "Beneficiario #" + idBen : "N/D");

        Integer calif = null;
        try {
            calif = rs.getObject("calificacion", Integer.class);
        } catch (Exception ignored) {
            String califStr = rs.getString("calificacion");
            if (califStr != null && !califStr.isBlank()) {
                try {
                    calif = Integer.valueOf(califStr.trim());
                } catch (NumberFormatException ignoredEx) {
                    calif = null;
                }
            }
        }

        return new EvaluacionResponse(
                idEval,
                idEval,
                idBen,
                benNombre,
                fecha,
                calif,
                rs.getString("estado_funcionamiento"),
                rs.getString("observaciones")
        );
    };

    public BeneficiarioService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BeneficiarioResponse> findAllBeneficiarios() {
        String sql = """
                SELECT id_beneficiario, tipo_beneficiario, institucion, necesidad_tecnologica
                FROM beneficiarios
                ORDER BY id_beneficiario ASC
                """;
        return jdbcTemplate.query(sql, beneficiarioRowMapper);
    }

    public Optional<BeneficiarioResponse> findBeneficiarioById(int id) {
        String sql = """
                SELECT id_beneficiario, tipo_beneficiario, institucion, necesidad_tecnologica
                FROM beneficiarios
                WHERE id_beneficiario = ?
                """;
        return jdbcTemplate.query(sql, beneficiarioRowMapper, id).stream().findFirst();
    }

    public BeneficiarioResponse createBeneficiario(BeneficiarioRequest req) {
        String sql = """
                INSERT INTO beneficiarios (tipo_beneficiario, institucion, necesidad_tecnologica)
                VALUES (?, ?, ?)
                RETURNING id_beneficiario
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                req.getTipo_beneficiario().trim(),
                req.getInstitucion().trim(),
                req.getNecesidad_tecnologica().trim()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar el beneficiario");
        }

        return findBeneficiarioById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar el beneficiario"));
    }

    public List<EvaluacionResponse> findAllEvaluaciones() {
        String sql = """
                SELECT ev.id_evaluacion,
                       ev.fecha_evaluacion,
                       ev.calificacion,
                       ev.estado_funcionamiento,
                       ev.observaciones,
                       ev.id_beneficiario,
                       b.institucion,
                       b.tipo_beneficiario
                FROM evaluaciones ev
                LEFT JOIN beneficiarios b ON ev.id_beneficiario = b.id_beneficiario
                ORDER BY ev.id_evaluacion DESC
                """;
        return jdbcTemplate.query(sql, evaluacionRowMapper);
    }

    public Optional<EvaluacionResponse> findEvaluacionById(int id) {
        String sql = """
                SELECT ev.id_evaluacion,
                       ev.fecha_evaluacion,
                       ev.calificacion,
                       ev.estado_funcionamiento,
                       ev.observaciones,
                       ev.id_beneficiario,
                       b.institucion,
                       b.tipo_beneficiario
                FROM evaluaciones ev
                LEFT JOIN beneficiarios b ON ev.id_beneficiario = b.id_beneficiario
                WHERE ev.id_evaluacion = ?
                """;
        return jdbcTemplate.query(sql, evaluacionRowMapper, id).stream().findFirst();
    }

    public EvaluacionResponse createEvaluacion(EvaluacionRequest req) {
        validarBeneficiario(req.getID_Beneficiario());

        String sql = """
                INSERT INTO evaluaciones (
                    fecha_evaluacion, calificacion, estado_funcionamiento,
                    observaciones, id_beneficiario
                )
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_evaluacion
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Date.valueOf(req.getFecha_evaluacion()),
                req.getCalificacion(),
                req.getEstado_funcionamiento().trim(),
                textoOpcional(req.getObservaciones()),
                req.getID_Beneficiario()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la evaluación");
        }

        return findEvaluacionById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la evaluación"));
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

    private String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return valor.trim();
    }
}