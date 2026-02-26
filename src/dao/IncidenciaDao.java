/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import modelos.Incidencia;
import modelos.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Julen Profe
 */
public class IncidenciaDao {

    public void crear(Incidencia incidencia) throws SQLException {
        String sql = "INSERT INTO incidencias (titulo, descripcion, fecha_alta, estado, prioridad, " + "id_autor, id_tecnico_asignado, id_incidencia_anterior, activa) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            //Muy importante, preparamos las consultas y hacemos bind de las ? para evitar la inyección de código
            stmt.setString(1, incidencia.getTitulo());
            stmt.setString(2, incidencia.getDescripcion());
            stmt.setTimestamp(3, Timestamp.valueOf(incidencia.getFechaAlta()));
            stmt.setString(4, incidencia.getEstado().name());
            stmt.setString(5, incidencia.getPrioridad().name());
            stmt.setInt(6, incidencia.getAutor().getIdUsuario());

            if (incidencia.getTecnicoAsignado() != null) {
                stmt.setInt(7, incidencia.getTecnicoAsignado().getIdUsuario());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }

            if (incidencia.getIncidenciaAnterior() != null) {
                stmt.setInt(8, incidencia.getIncidenciaAnterior().getIdIncidencia());
            } else {
                stmt.setNull(8, Types.INTEGER);
            }

            stmt.setBoolean(9, incidencia.isActiva());

            stmt.executeUpdate();

            // Obtener el ID generado
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    incidencia.setIdIncidencia(generatedKeys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Incidencia incidencia) throws SQLException {
        String sql = "UPDATE incidencias SET titulo = ?, descripcion = ?, fecha_inicio = ?, " + "fecha_fin = ?, estado = ?, prioridad = ?, id_tecnico_asignado = ?, activa = ? " + "WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, incidencia.getTitulo());
            stmt.setString(2, incidencia.getDescripcion());

            if (incidencia.getFechaInicio() != null) {
                stmt.setTimestamp(3, Timestamp.valueOf(incidencia.getFechaInicio()));
            } else {
                stmt.setNull(3, Types.TIMESTAMP);
            }

            if (incidencia.getFechaFin() != null) {
                stmt.setTimestamp(4, Timestamp.valueOf(incidencia.getFechaFin()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }

            stmt.setString(5, incidencia.getEstado().name());
            stmt.setString(6, incidencia.getPrioridad().name());

            if (incidencia.getTecnicoAsignado() != null) {
                stmt.setInt(7, incidencia.getTecnicoAsignado().getIdUsuario());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }

            stmt.setBoolean(8, incidencia.isActiva());
            stmt.setInt(9, incidencia.getIdIncidencia());

            stmt.executeUpdate();
        }
    }

    public List<Incidencia> obtenerIncidenciasAbiertas() throws SQLException {
        String sql = "SELECT i.*, ua.nombre as autor_nombre, ua.apellidos as autor_apellidos, " + "ut.nombre as tecnico_nombre, ut.apellidos as tecnico_apellidos " + "FROM incidencias i " + "LEFT JOIN usuarios ua ON i.id_autor = ua.id_usuario " + "LEFT JOIN usuarios ut ON i.id_tecnico_asignado = ut.id_usuario " + "WHERE i.activa = TRUE AND i.estado != 'CERRADA' " + "ORDER BY i.fecha_alta DESC";

        return obtenerIncidenciasConQuery(sql);
    }

    public List<Incidencia> obtenerIncidenciasPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT i.*, ua.nombre as autor_nombre, ua.apellidos as autor_apellidos, " + "ut.nombre as tecnico_nombre, ut.apellidos as tecnico_apellidos " + "FROM incidencias i " + "LEFT JOIN usuarios ua ON i.id_autor = ua.id_usuario " + "LEFT JOIN usuarios ut ON i.id_tecnico_asignado = ut.id_usuario " + "WHERE i.id_autor = ? AND i.activa = TRUE " + "ORDER BY i.fecha_alta DESC";

        List<Incidencia> incidencias = new ArrayList<>();
        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    incidencias.add(mapearIncidencia(rs));
                }
            }
        }
        return incidencias;
    }

    public Incidencia obtenerPorId(int id) throws SQLException {
        String sql = "SELECT i.*, ua.nombre as autor_nombre, ua.apellidos as autor_apellidos, " + "ut.nombre as tecnico_nombre, ut.apellidos as tecnico_apellidos " + "FROM incidencias i " + "LEFT JOIN usuarios ua ON i.id_autor = ua.id_usuario " + "LEFT JOIN usuarios ut ON i.id_tecnico_asignado = ut.id_usuario " + "WHERE i.id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearIncidencia(rs);
                }
            }
        }
        return null;
    }

    private List<Incidencia> obtenerIncidenciasConQuery(String sql) throws SQLException {
        List<Incidencia> incidencias = new ArrayList<>();

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                incidencias.add(mapearIncidencia(rs));
            }
        }
        return incidencias;
    }

    private Incidencia mapearIncidencia(ResultSet rs) throws SQLException {
        Incidencia incidencia = new Incidencia();
        incidencia.setIdIncidencia(rs.getInt("id_incidencia"));
        incidencia.setTitulo(rs.getString("titulo"));
        incidencia.setDescripcion(rs.getString("descripcion"));
        incidencia.setFechaAlta(rs.getTimestamp("fecha_alta").toLocalDateTime());
        incidencia.setActiva(rs.getBoolean("activa"));

        Timestamp fechaInicio = rs.getTimestamp("fecha_inicio");
        if (fechaInicio != null) {
            incidencia.setFechaInicio(fechaInicio.toLocalDateTime());
        }

        Timestamp fechaFin = rs.getTimestamp("fecha_fin");
        if (fechaFin != null) {
            incidencia.setFechaFin(fechaFin.toLocalDateTime());
        }

        incidencia.setEstado(Incidencia.Estado.valueOf(rs.getString("estado")));
        incidencia.setPrioridad(Incidencia.Prioridad.valueOf(rs.getString("prioridad")));
        incidencia.setActiva(rs.getBoolean("activa"));

        // Mapear autor
        Usuario autor = new Usuario();
        autor.setIdUsuario(rs.getInt("id_autor"));
        autor.setNombre(rs.getString("autor_nombre"));
        autor.setApellidos(rs.getString("autor_apellidos"));
        incidencia.setAutor(autor);

        // Mapear técnico si existe
        if (rs.getInt("id_tecnico_asignado") != 0) {
            Usuario tecnico = new Usuario();
            tecnico.setIdUsuario(rs.getInt("id_tecnico_asignado"));
            tecnico.setNombre(rs.getString("tecnico_nombre"));
            tecnico.setApellidos(rs.getString("tecnico_apellidos"));
            incidencia.setTecnicoAsignado(tecnico);
        }

        return incidencia;
    }

    //Este metodo es para devolver todas las incidencias activas
    public List<Incidencia> obtenerTodasIncidencias() throws SQLException {
        return obtenerIncidenciasBase(false);
    }

    //Este metodo es para devolver todas las incidencias incluyendo inactivas que uso para que el admin las pueda ver
    public List<Incidencia> obtenerTodasIncidenciasAdmin() throws SQLException {
        return obtenerIncidenciasBase(true);
    }

    //Es un metodo para recoger todas las incidencias activas
    private List<Incidencia> obtenerIncidenciasBase(boolean incluirInactivas) throws SQLException {
        List<Incidencia> incidencias = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT i.*, ua.nombre AS autor_nombre, ua.apellidos AS autor_apellidos, " + "ut.nombre AS tecnico_nombre, ut.apellidos AS tecnico_apellidos " + "FROM incidencias i " + "LEFT JOIN usuarios ua ON i.id_autor = ua.id_usuario " + "LEFT JOIN usuarios ut ON i.id_tecnico_asignado = ut.id_usuario ");

        //Este string builder es el que hace de filtro para que se vean solo las activas
        if (!incluirInactivas) {
            sql.append("WHERE i.activa = TRUE");
        }

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql.toString()); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                incidencias.add(mapearIncidencia(rs));
            }
        }
        return incidencias;
    }

    //Este metodo es para que las incidencias solo las vean los usuarios que las han creado y las que esten abiertas
    public List<Incidencia> obtenerPorAutorYEstado(int idAutor, Incidencia.Estado estado) throws SQLException {
        List<Incidencia> listaIncidencias = new ArrayList<>();

        String sql = "SELECT i.*, " + "a.nombre AS autor_nombre, a.apellidos AS autor_apellidos, " + "t.nombre AS tecnico_nombre, t.apellidos AS tecnico_apellidos " + "FROM incidencias i " + "JOIN usuarios a ON i.id_autor = a.id_usuario " + "LEFT JOIN usuarios t ON i.id_tecnico_asignado = t.id_usuario " + "WHERE i.id_autor = ? AND i.estado = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);
            stmt.setString(2, estado.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    listaIncidencias.add(mapearIncidencia(rs));
                }
            }
        }
        return listaIncidencias;
    }

    //Este metodo es para los tecnicos que les devuelva todas las incidencias sin tecnico asignado o las en las que este el asignado
    public List<Incidencia> obtenerIncidenciasParaTecnico(int idTecnico, Incidencia.Estado estadoFiltro) throws SQLException {
        List<Incidencia> incidencias = new ArrayList<>();
        int paramIndex = 1;

        String sqlBase = "SELECT i.*, " + "a.nombre AS autor_nombre, a.apellidos AS autor_apellidos, " + "t.nombre AS tecnico_nombre, t.apellidos AS tecnico_apellidos " + "FROM incidencias i " + "JOIN usuarios a ON i.id_autor = a.id_usuario " + "LEFT JOIN usuarios t ON i.id_tecnico_asignado = t.id_usuario ";
        //Este string builder es el que hace de filtro para que el tecnico solo vea las que ya haya tomado o no tengan tecnico
        StringBuilder sqlBuilder = new StringBuilder(sqlBase).append("WHERE (i.id_tecnico_asignado = ? OR i.id_tecnico_asignado IS NULL)");

        if (estadoFiltro != null) {
            sqlBuilder.append("AND i.estado = ? ");
        }

        sqlBuilder.append("ORDER BY i.prioridad DESC, i.fecha_alta ASC");

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {

            stmt.setInt(paramIndex++, idTecnico);

            if (estadoFiltro != null) {
                stmt.setString(paramIndex, estadoFiltro.name());
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    incidencias.add(mapearIncidencia(rs));
                }
            }
        }
        return incidencias;
    }

    //Este metodo es para que cuando el tecnico tome la incidencia, la actualice y la ponga en proceso y le añada la fecha de inicio automaticamente
    public void asignarTecnicoYIniciar(int idIncidencia, int idTecnico) throws SQLException {
        String sql = "UPDATE incidencias SET id_tecnico_asignado = ?, estado = 'EN_PROCESO', fecha_inicio = NOW() WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTecnico);
            stmt.setInt(2, idIncidencia);
            stmt.executeUpdate();
        }
    }

    //Este es el metodo del admin de asignar tecnicos a incidencias y pone la pone en proceso y le añade la fecha de inicio automaticamente
    public void asignarTecnico(int idIncidencia, int idTecnico, Incidencia.Estado nuevoEstado) throws SQLException {
        String sql = "UPDATE incidencias SET id_tecnico_asignado = ?, estado = ?, " + "fecha_inicio = CASE " + "WHEN fecha_inicio IS NULL AND ? = 'EN_PROCESO' THEN NOW() " + "ELSE fecha_inicio END " + "WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTecnico);
            stmt.setString(2, nuevoEstado.name());
            stmt.setString(3, nuevoEstado.name());
            stmt.setInt(4, idIncidencia);
            stmt.executeUpdate();
        }
    }

    //Este metodo es del tecnico para que pueda solucionar las incidencias
    public void actualizarEstadoYPrioridad(Incidencia incidencia, Incidencia.Estado nuevoEstado, Incidencia.Prioridad nuevaPrioridad) throws SQLException {

        Timestamp fechaFin = (nuevoEstado == Incidencia.Estado.CERRADA) ? Timestamp.valueOf(java.time.LocalDateTime.now()) : null;

        String sql = "UPDATE incidencias SET estado = ?, prioridad = ?, fecha_fin = ? WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nuevoEstado.name());
            stmt.setString(2, nuevaPrioridad.name());

            if (fechaFin != null) {
                stmt.setTimestamp(3, fechaFin);
            } else {
                stmt.setNull(3, Types.TIMESTAMP);
            }

            stmt.setInt(4, incidencia.getIdIncidencia());
            stmt.executeUpdate();
        }
    }

    //Es para cambiar el estado a cerrado
    public void cerrarIncidencia(int idIncidencia, Incidencia.Estado estado, Timestamp fechaFin) throws SQLException {
        String sql = "UPDATE incidencias SET estado = ?, fecha_fin = ? WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, estado.name());
            stmt.setTimestamp(2, fechaFin);
            stmt.setInt(3, idIncidencia);
            stmt.executeUpdate();
        }
    }

    //Es para cambiar el estado de cerrado
    public void reabrirIncidencia(int idIncidencia, Incidencia.Estado estado) throws SQLException {
        String sql = "UPDATE incidencias SET estado = ?, fecha_fin = NULL, activa = ? WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, estado.name());
            stmt.setBoolean(2, true);
            stmt.setInt(3, idIncidencia);
            stmt.executeUpdate();
        }
    }

    //Es para cambiar el campo de activa a 0 y cerrarla. Esto lo he hecho asi porque eliminar asi las incidencias permite poder recuperarlas en un futuro
    public void darDeBaja(int idIncidencia) throws SQLException {
        String sql = "UPDATE incidencias SET activa = FALSE, estado = 'CERRADA', fecha_fin = NOW() WHERE id_incidencia = ?";

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idIncidencia);
            stmt.executeUpdate();
        }
    }

    //Metodo para borrar los historicos para poder eliminar las incidencias resueltas
    public int eliminarHistoricosDeIncidenciasCerradas() throws SQLException {
        String sqlDeleteHistoricos = "DELETE hr FROM historico_resoluciones hr " +
                "JOIN incidencias i ON hr.id_incidencia = i.id_incidencia " +
                "WHERE i.estado = 'CERRADA' AND i.activa = FALSE";
        int filasEliminadas;
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sqlDeleteHistoricos)) {
            filasEliminadas = stmt.executeUpdate();
        }
        return filasEliminadas;
    }

    //Este metodo lo tiene el admin para eliminar todas las incidencias que han sido borradas de forma logica
    public int eliminarIncidenciasCerradas() throws SQLException {
        String sqlDeleteIncidencias = "DELETE FROM incidencias WHERE estado = 'CERRADA' AND activa = FALSE";
        int filasEliminadas;

        try (Connection conn = ConexionBD.getConexion(); PreparedStatement stmt = conn.prepareStatement(sqlDeleteIncidencias)) {
            filasEliminadas = stmt.executeUpdate();
        }
        return filasEliminadas;
    }

}
