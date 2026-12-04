package com.example.reparatec2.services;

import com.example.reparatec2.dto.CategoriaRequest;
import com.example.reparatec2.dto.CategoriaResponse;
import com.example.reparatec2.dto.EquipoRequest;
import com.example.reparatec2.dto.EquipoResponse;
import com.example.reparatec2.dto.HistorialEquipoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EquipoService {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CategoriaResponse> categoriaRowMapper = (rs, rowNum) -> new CategoriaResponse(
            rs.getInt("id_categoria"),
            rs.getString("nombre_categoria"),
            rs.getString("descripcion"),
            rs.getString("estado")
    );

    private final RowMapper<EquipoResponse> equipoRowMapper = (rs, rowNum) -> {
        int idEq = rs.getInt("id_equipo");
        Integer idCat = rs.getObject("id_categoria", Integer.class);
        Integer idDon = rs.getObject("id_donacion", Integer.class);
        Date fechaSql = rs.getDate("fecha_registro");
        LocalDate fechaReg = fechaSql != null ? fechaSql.toLocalDate() : null;

        String tipoEntrega = rs.getString("tipo_entrega");
        Date fechaDonSql = rs.getDate("fecha_donacion");
        String donacionInfo = (idDon != null)
                ? "#" + idDon + (fechaDonSql != null ? " — " + fechaDonSql : "")
                + (tipoEntrega != null && !tipoEntrega.isBlank() ? " (" + tipoEntrega + ")" : "")
                : "Sin donación asociada";

        return new EquipoResponse(
                idEq,
                idEq,
                rs.getString("codigo_inventario"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getString("numero_de_serie"),
                rs.getString("procesador"),
                rs.getString("memoria_ram"),
                rs.getString("capacidad_almacenamiento"),
                rs.getString("sistema_operativo"),
                rs.getString("perfil_rendimiento"),
                fechaReg,
                rs.getString("estado_equipo"),
                idCat,
                rs.getString("nombre_categoria"),
                idDon,
                donacionInfo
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

    public EquipoService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CategoriaResponse> findAllCategorias() {
        String sql = """
                SELECT id_categoria, nombre_categoria, descripcion, estado
                FROM categorias
                ORDER BY id_categoria ASC
                """;
        return jdbcTemplate.query(sql, categoriaRowMapper);
    }

    public CategoriaResponse createCategoria(CategoriaRequest req) {
        if (req == null || req.getNombre_categoria() == null || req.getNombre_categoria().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la categoría es obligatorio");
        }
        if (req.getDescripcion() == null || req.getDescripcion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripción es obligatoria");
        }
        if (req.getEstado() == null || req.getEstado().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }

        String insertSql = """
                INSERT INTO categorias (nombre_categoria, descripcion, estado)
                VALUES (?, ?, ?)
                RETURNING id_categoria
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                insertSql,
                Integer.class,
                req.getNombre_categoria().trim(),
                req.getDescripcion().trim(),
                req.getEstado().trim()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar la categoría");
        }

        String selectSql = """
                SELECT id_categoria, nombre_categoria, descripcion, estado
                FROM categorias
                WHERE id_categoria = ?
                """;

        return jdbcTemplate.query(selectSql, categoriaRowMapper, idGenerado)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo consultar la categoría creada"));
    }

    public List<EquipoResponse> findAll() {
        String sql = """
                SELECT e.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo,
                       e.numero_de_serie,
                       e.procesador,
                       e.memoria_ram,
                       e.capacidad_almacenamiento,
                       e.sistema_operativo,
                       e.perfil_rendimiento,
                       e.fecha_registro,
                       e.estado_equipo,
                       e.id_categoria,
                       c.nombre_categoria,
                       e.id_donacion,
                       d.fecha_donacion,
                       d.tipo_entrega
                FROM equipos e
                LEFT JOIN categorias c ON e.id_categoria = c.id_categoria
                LEFT JOIN donaciones d ON e.id_donacion = d.id_donacion
                ORDER BY e.id_equipo DESC
                """;
        return jdbcTemplate.query(sql, equipoRowMapper);
    }

    public Optional<EquipoResponse> findById(int id) {
        String sql = """
                SELECT e.id_equipo,
                       e.codigo_inventario,
                       e.marca,
                       e.modelo,
                       e.numero_de_serie,
                       e.procesador,
                       e.memoria_ram,
                       e.capacidad_almacenamiento,
                       e.sistema_operativo,
                       e.perfil_rendimiento,
                       e.fecha_registro,
                       e.estado_equipo,
                       e.id_categoria,
                       c.nombre_categoria,
                       e.id_donacion,
                       d.fecha_donacion,
                       d.tipo_entrega
                FROM equipos e
                LEFT JOIN categorias c ON e.id_categoria = c.id_categoria
                LEFT JOIN donaciones d ON e.id_donacion = d.id_donacion
                WHERE e.id_equipo = ?
                """;
        return jdbcTemplate.query(sql, equipoRowMapper, id).stream().findFirst();
    }

    public EquipoResponse create(EquipoRequest req) {
        validarReferencias(req.getID_Categoria(), req.getID_Donacion());

        String sql = """
                INSERT INTO equipos (
                    codigo_inventario, marca, modelo, numero_de_serie,
                    procesador, memoria_ram, capacidad_almacenamiento,
                    sistema_operativo, perfil_rendimiento, fecha_registro,
                    estado_equipo, id_categoria, id_donacion
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_equipo
                """;

        Integer idGenerado = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                req.getCodigo_inventario().trim(),
                req.getMarca().trim(),
                req.getModelo().trim(),
                req.getNumero_de_serie().trim(),
                limpiarOpcional(req.getProcesador(), "N/A"),
                limpiarOpcional(req.getMemoria_ram(), "N/A"),
                limpiarOpcional(req.getCapacidad_almacenamiento(), "N/A"),
                limpiarOpcional(req.getSistema_operativo(), "N/A"),
                req.getPerfil_rendimiento().trim(),
                Date.valueOf(req.getFecha_registro()),
                req.getEstado_equipo().trim(),
                req.getID_Categoria(),
                req.getID_Donacion()
        );

        if (idGenerado == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo registrar el equipo");
        }

        return findById(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar el equipo creado"));
    }

    public EquipoResponse update(int id, EquipoRequest req) {
        findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
        validarReferencias(req.getID_Categoria(), req.getID_Donacion());

        String sql = """
                UPDATE equipos
                SET codigo_inventario = ?,
                    marca = ?,
                    modelo = ?,
                    numero_de_serie = ?,
                    procesador = ?,
                    memoria_ram = ?,
                    capacidad_almacenamiento = ?,
                    sistema_operativo = ?,
                    perfil_rendimiento = ?,
                    fecha_registro = ?,
                    estado_equipo = ?,
                    id_categoria = ?,
                    id_donacion = ?
                WHERE id_equipo = ?
                """;

        jdbcTemplate.update(
                sql,
                req.getCodigo_inventario().trim(),
                req.getMarca().trim(),
                req.getModelo().trim(),
                req.getNumero_de_serie().trim(),
                limpiarOpcional(req.getProcesador(), "N/A"),
                limpiarOpcional(req.getMemoria_ram(), "N/A"),
                limpiarOpcional(req.getCapacidad_almacenamiento(), "N/A"),
                limpiarOpcional(req.getSistema_operativo(), "N/A"),
                req.getPerfil_rendimiento().trim(),
                Date.valueOf(req.getFecha_registro()),
                req.getEstado_equipo().trim(),
                req.getID_Categoria(),
                req.getID_Donacion(),
                id
        );

        return findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
    }

    public void delete(int id) {
        int filas = jdbcTemplate.update("DELETE FROM equipos WHERE id_equipo = ?", id);
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado");
        }
    }

    public List<HistorialEquipoResponse> findHistorialByEquipoId(int idEquipo) {
        findById(idEquipo).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));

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
                WHERE h.id_equipo = ?
                ORDER BY h.fecha_movimiento DESC, h.id_historial DESC
                """;
        return jdbcTemplate.query(sql, historialRowMapper, idEquipo);
    }

    private void validarReferencias(Integer idCategoria, Integer idDonacion) {
        if (idCategoria != null) {
            Integer existeCat = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM categorias WHERE id_categoria = ?",
                    Integer.class,
                    idCategoria
            );
            if (existeCat == null || existeCat == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría seleccionada no existe");
            }
        }

        if (idDonacion != null) {
            Integer existeDon = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM donaciones WHERE id_donacion = ?",
                    Integer.class,
                    idDonacion
            );
            if (existeDon == null || existeDon == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La donación seleccionada no existe");
            }
        }
    }

    private String limpiarOpcional(String valor, String porDefecto) {
        if (valor == null || valor.isBlank()) {
            return porDefecto;
        }
        return valor.trim();
    }
}