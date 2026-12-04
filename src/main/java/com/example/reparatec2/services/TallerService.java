package com.example.reparatec2.services;

import com.example.reparatec2.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TallerService {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<TecnicoResponse> tecnicoRowMapper = (rs, rowNum) -> {
        int idTec = rs.getInt("id_tecnico");
        return new TecnicoResponse(
                idTec,
                idTec,
                rs.getString("especialidad"),
                rs.getString("disponibilidad")
        );
    };

    private final RowMapper<DiagnosticoResponse> diagnosticoRowMapper = (rs, rowNum) -> {
        int idDiag = rs.getInt("id_diagnostico");
        Integer idEq = rs.getObject("id_equipo", Integer.class);
        Date fechaSql = rs.getDate("fecha_diagnostico");
        LocalDate fecha = fechaSql != null ? fechaSql.toLocalDate() : null;
        String estadoFisico = rs.getString("estado_fisico");
        String repReq = rs.getString("reparacion_requerida");

        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        String eqNombre = (marca != null || modelo != null)
                ? ((marca != null ? marca : "") + " " + (modelo != null ? modelo : "")).trim()
                : (idEq != null ? "Equipo #" + idEq : "N/D");

        return new DiagnosticoResponse(
                idDiag,
                idDiag,
                idEq,
                rs.getString("codigo_inventario"),
                eqNombre,
                fecha,
                estadoFisico,
                estadoFisico,
                rs.getString("problema_detectado"),
                repReq,
                repReq,
                rs.getString("observaciones")
        );
    };

    private final RowMapper<ReparacionResponse> reparacionRowMapper = (rs, rowNum) -> {
        int idRep = rs.getInt("id_reparacion");
        Integer idDiag = rs.getObject("id_diagnostico", Integer.class);
        Integer idTec = rs.getObject("id_tecnico", Integer.class);
        Integer idEq = rs.getObject("id_equipo", Integer.class);

        Date fIniSql = rs.getDate("fecha_inicio");
        Date fFinSql = rs.getDate("fecha_termino");

        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        String eqNombre = (marca != null || modelo != null)
                ? ((marca != null ? marca : "") + " " + (modelo != null ? modelo : "")).trim()
                : (idEq != null ? "Equipo #" + idEq : "Equipo N/D");

        String esp = rs.getString("especialidad");
        String tecNombre = idTec != null
                ? "Técnico #" + idTec + (esp != null && !esp.isBlank() ? " (" + esp + ")" : "")
                : "Sin técnico";

        BigDecimal cEst = rs.getBigDecimal("costo_estimado");
        BigDecimal cFin = rs.getBigDecimal("costo_final");

        return new ReparacionResponse(
                idRep,
                idRep,
                idDiag,
                idTec,
                tecNombre,
                idEq,
                rs.getString("codigo_inventario"),
                eqNombre,
                rs.getString("problema_detectado"),
                fIniSql != null ? fIniSql.toLocalDate() : null,
                fFinSql != null ? fFinSql.toLocalDate() : null,
                rs.getString("descripcion_trabajo"),
                cEst != null ? cEst : BigDecimal.ZERO,
                cFin != null ? cFin : BigDecimal.ZERO,
                rs.getString("estado_reparacion")
        );
    };

    private final RowMapper<ComponenteResponse> componenteRowMapper = (rs, rowNum) -> {
        int idComp = rs.getInt("id_componente");
        BigDecimal precio = rs.getBigDecimal("precio");
        return new ComponenteResponse(
                idComp,
                idComp,
                rs.getString("nombre_componente"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getString("numero_de_serie"),
                rs.getString("descripcion"),
                precio != null ? precio : BigDecimal.ZERO,
                rs.getString("existencia")
        );
    };

    private final RowMapper<DetalleComponenteResponse> detalleRowMapper = (rs, rowNum) -> {
        int idDet = rs.getInt("id_detalle");
        Integer idRep = rs.getObject("id_reparacion", Integer.class);
        Integer idComp = rs.getObject("id_componente", Integer.class);
        String cantStr = rs.getString("cantidad_utilizada");
        BigDecimal costoUnit = rs.getBigDecimal("costo_unitario");
        BigDecimal costo = costoUnit != null ? costoUnit : BigDecimal.ZERO;

        BigDecimal cantidadNum = BigDecimal.ZERO;
        if (cantStr != null) {
            try {
                cantidadNum = new BigDecimal(cantStr.trim().split("\\s+")[0]);
            } catch (NumberFormatException ignored) {
                cantidadNum = BigDecimal.ZERO;
            }
        }
        BigDecimal subtotal = costo.multiply(cantidadNum);

        String codInv = rs.getString("codigo_inventario");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        String eqLabel = ((codInv != null ? codInv + " · " : "") + ((marca != null ? marca : "") + " " + (modelo != null ? modelo : "")).trim()).trim();

        return new DetalleComponenteResponse(
                idDet,
                idDet,
                idRep,
                idRep != null ? "Reparación #" + idRep : "N/D",
                eqLabel.isEmpty() ? "N/D" : eqLabel,
                idComp,
                rs.getString("nombre_componente"),
                cantStr != null ? cantStr : "0",
                costo,
                subtotal
        );
    };

    public TallerService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TecnicoResponse> findAllTecnicos() {
        String sql = "SELECT id_tecnico, especialidad, disponibilidad FROM tecnicos ORDER BY id_tecnico ASC";
        return jdbcTemplate.query(sql, tecnicoRowMapper);
    }

    public TecnicoResponse createTecnico(TecnicoRequest req) {
        if (req == null || req.getEspecialidad() == null || req.getEspecialidad().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La especialidad es obligatoria");
        }
        if (req.getDisponibilidad() == null || req.getDisponibilidad().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La disponibilidad es obligatoria");
        }

        String insertSql = """
                INSERT INTO tecnicos (especialidad, disponibilidad)
                VALUES (?, ?)
                RETURNING id_tecnico
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                insertSql,
                Integer.class,
                req.getEspecialidad().trim(),
                req.getDisponibilidad().trim()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar el técnico");
        }

        String selectSql = """
                SELECT id_tecnico, especialidad, disponibilidad
                FROM tecnicos
                WHERE id_tecnico = ?
                """;

        return jdbcTemplate.query(selectSql, tecnicoRowMapper, idGenerado)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo consultar el técnico creado"));
    }

    public List<DiagnosticoResponse> findAllDiagnosticos() {
        String sql = """
                SELECT d.id_diagnostico,
                       d.fecha_diagnostico,
                       d.problema_detectado,
                       d.estado_fisico,
                       d.reparacion_requerida,
                       d.observaciones,
                       d.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo
                FROM diagnosticos d
                LEFT JOIN equipos e ON d.id_equipo = e.id_equipo
                ORDER BY d.id_diagnostico DESC
                """;
        return jdbcTemplate.query(sql, diagnosticoRowMapper);
    }

    public Optional<DiagnosticoResponse> findDiagnosticoById(int id) {
        String sql = """
                SELECT d.id_diagnostico,
                       d.fecha_diagnostico,
                       d.problema_detectado,
                       d.estado_fisico,
                       d.reparacion_requerida,
                       d.observaciones,
                       d.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo
                FROM diagnosticos d
                LEFT JOIN equipos e ON d.id_equipo = e.id_equipo
                WHERE d.id_diagnostico = ?
                """;
        return jdbcTemplate.query(sql, diagnosticoRowMapper, id).stream().findFirst();
    }

    public DiagnosticoResponse createDiagnostico(DiagnosticoRequest req) {
        validarEquipo(req.getID_Equipo());

        String sql = """
                INSERT INTO diagnosticos (
                    fecha_diagnostico, problema_detectado, estado_fisico,
                    reparacion_requerida, observaciones, id_equipo
                )
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_diagnostico
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Date.valueOf(req.getFecha_diagnostico()),
                req.getProblema_detectado().trim(),
                req.getEstado_base().trim(),
                textoOpcional(req.getRefaccion_requerida()),
                textoOpcional(req.getObservaciones()),
                req.getID_Equipo()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar el diagnóstico");
        }

        return findDiagnosticoById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar el diagnóstico"));
    }

    public List<ReparacionResponse> findAllReparaciones() {
        String sql = """
                SELECT r.id_reparacion,
                       r.fecha_inicio,
                       r.fecha_termino,
                       r.descripcion_trabajo,
                       r.costo_estimado,
                       r.costo_final,
                       r.estado_reparacion,
                       r.id_diagnostico,
                       r.id_tecnico,
                       t.especialidad,
                       d.id_equipo,
                       d.problema_detectado,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo
                FROM reparaciones r
                LEFT JOIN diagnosticos d ON r.id_diagnostico = d.id_diagnostico
                LEFT JOIN tecnicos t ON r.id_tecnico = t.id_tecnico
                LEFT JOIN equipos e ON d.id_equipo = e.id_equipo
                ORDER BY r.id_reparacion DESC
                """;
        return jdbcTemplate.query(sql, reparacionRowMapper);
    }

    public Optional<ReparacionResponse> findReparacionById(int id) {
        String sql = """
                SELECT r.id_reparacion,
                       r.fecha_inicio,
                       r.fecha_termino,
                       r.descripcion_trabajo,
                       r.costo_estimado,
                       r.costo_final,
                       r.estado_reparacion,
                       r.id_diagnostico,
                       r.id_tecnico,
                       t.especialidad,
                       d.id_equipo,
                       d.problema_detectado,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo
                FROM reparaciones r
                LEFT JOIN diagnosticos d ON r.id_diagnostico = d.id_diagnostico
                LEFT JOIN tecnicos t ON r.id_tecnico = t.id_tecnico
                LEFT JOIN equipos e ON d.id_equipo = e.id_equipo
                WHERE r.id_reparacion = ?
                """;
        return jdbcTemplate.query(sql, reparacionRowMapper, id).stream().findFirst();
    }

    public ReparacionResponse createReparacion(ReparacionRequest req) {
        validarDiagnostico(req.getID_Diagnostico());
        validarTecnico(req.getID_Tecnico());

        BigDecimal costoFinal = req.getCosto_final() != null ? req.getCosto_final() : BigDecimal.ZERO;
        Date fTermino = req.getFecha_termino() != null ? Date.valueOf(req.getFecha_termino()) : null;

        String sql = """
                INSERT INTO reparaciones (
                    fecha_inicio, fecha_termino, descripcion_trabajo,
                    costo_estimado, costo_final, estado_reparacion,
                    id_diagnostico, id_tecnico
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_reparacion
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                Date.valueOf(req.getFecha_inicio()),
                fTermino,
                req.getDescripcion_trabajo().trim(),
                req.getCosto_estimado(),
                costoFinal,
                req.getEstado_reparacion().trim(),
                req.getID_Diagnostico(),
                req.getID_Tecnico()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la reparación");
        }

        return findReparacionById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la reparación"));
    }

    public List<ComponenteResponse> findAllComponentes() {
        String sql = """
                SELECT id_componente, nombre_componente, marca, modelo,
                       numero_de_serie, descripcion, precio, existencia
                FROM componentes
                ORDER BY id_componente ASC
                """;
        return jdbcTemplate.query(sql, componenteRowMapper);
    }

    public Optional<ComponenteResponse> findComponenteById(int id) {
        String sql = """
                SELECT id_componente, nombre_componente, marca, modelo,
                       numero_de_serie, descripcion, precio, existencia
                FROM componentes
                WHERE id_componente = ?
                """;
        return jdbcTemplate.query(sql, componenteRowMapper, id).stream().findFirst();
    }

    public ComponenteResponse createComponente(ComponenteRequest req) {
        String sql = """
                INSERT INTO componentes (
                    nombre_componente, marca, modelo, numero_de_serie,
                    descripcion, precio, existencia
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id_componente
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                req.Nombre_componente().trim(),
                req.Marca().trim(),
                req.Modelo().trim(),
                req.Numero_de_serie().trim(),
                textoOpcional(req.Descripcion()),
                req.Precio(),
                req.Existencia().trim()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar el componente");
        }

        return findComponenteById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar el componente"));
    }

    public List<DetalleComponenteResponse> findAllDetallesComponentes() {
        String sql = """
                SELECT dc.id_detalle,
                       dc.cantidad_utilizada,
                       dc.costo_unitario,
                       dc.id_componente,
                       c.nombre_componente,
                       dc.id_reparacion,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo
                FROM detalles_componentes dc
                LEFT JOIN componentes c ON dc.id_componente = c.id_componente
                LEFT JOIN reparaciones r ON dc.id_reparacion = r.id_reparacion
                LEFT JOIN diagnosticos d ON r.id_diagnostico = d.id_diagnostico
                LEFT JOIN equipos e ON d.id_equipo = e.id_equipo
                ORDER BY dc.id_detalle DESC
                """;
        return jdbcTemplate.query(sql, detalleRowMapper);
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

    private void validarDiagnostico(Integer idDiag) {
        if (idDiag == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El diagnóstico es obligatorio");
        }
        Integer existe = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM diagnosticos WHERE id_diagnostico = ?",
                Integer.class,
                idDiag
        );
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El diagnóstico especificado no existe");
        }
    }

    private void validarTecnico(Integer idTec) {
        if (idTec == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El técnico es obligatorio");
        }
        Integer existe = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tecnicos WHERE id_tecnico = ?",
                Integer.class,
                idTec
        );
        if (existe == null || existe == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El técnico especificado no existe");
        }
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return valor.trim();
    }
}
