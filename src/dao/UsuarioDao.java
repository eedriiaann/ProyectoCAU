package dao;

import modelos.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDao {

    public Usuario autenticar(String email, String password) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE email = ? AND password = ? AND activo = TRUE";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public List<Usuario> obtenerTecnicos() throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE perfil IN ('TECNICO', 'ADMINISTRADOR') AND activo = TRUE";
        List<Usuario> tecnicos = new ArrayList<>();

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                tecnicos.add(mapearUsuario(rs));
            }
        }
        return tecnicos;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("id_usuario"));
        usuario.setEmail(rs.getString("email"));
        usuario.setPassword(rs.getString("password"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setApellidos(rs.getString("apellidos"));
        usuario.setPerfil(Usuario.Perfil.valueOf(rs.getString("perfil")));
        usuario.setActivo(rs.getBoolean("activo"));
        usuario.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        return usuario;
    }

    //Metodo de listar usuarios. En caso de que el perfilFiltro sea otro valor que no sea null o Todos se filtra por perfil, esto es para filtrar perfiles
    public List<Usuario> obtenerTodos(String perfilFiltro) throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE activo = TRUE";

        if (perfilFiltro != null && !"Todos".equalsIgnoreCase(perfilFiltro)) {
            sql += " AND perfil = ?";
        }

        sql += " ORDER BY apellidos, nombre";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (perfilFiltro != null && !"Todos".equalsIgnoreCase(perfilFiltro)) {
                stmt.setString(1, perfilFiltro.toUpperCase());
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(mapearUsuario(rs));
                }
            }
        }
        return usuarios;
    }

    //Crear
    public void crearUsuario(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (email, password, nombre, apellidos, perfil, activo) VALUES (?, ?, ?, ?, ?, TRUE)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, u.getEmail());
            stmt.setString(2, u.getPassword());
            stmt.setString(3, u.getNombre());
            stmt.setString(4, u.getApellidos());
            stmt.setString(5, u.getPerfil().name());

            stmt.executeUpdate();
        }
    }

    //Modificar
    public void modificarUsuario(Usuario u) throws SQLException {
        StringBuilder sql = new StringBuilder("UPDATE usuarios SET email = ?, nombre = ?, apellidos = ?, perfil = ?");
        if (u.getPassword() != null && !u.getPassword().isEmpty()) {
            sql.append(", password = ?");
        }
        sql.append(" WHERE id_usuario = ?");

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            stmt.setString(1, u.getEmail());
            stmt.setString(2, u.getNombre());
            stmt.setString(3, u.getApellidos());
            stmt.setString(4, u.getPerfil().name());

            int index = 5;
            if (u.getPassword() != null && !u.getPassword().isEmpty()) {
                stmt.setString(index++, u.getPassword());
            }
            stmt.setInt(index, u.getIdUsuario());

            stmt.executeUpdate();
        }
    }

    //Cambia el campo activo de los usuarios de 1 a 0 desactivandolos haciendo un borrado logico para evitar que haya problemas y poder hacer reactivar el usuario
    public void borrarUsuario(int idUsuario) throws SQLException {
        String sql = "UPDATE usuarios SET activo = false WHERE id_usuario = ?";
        Connection con = ConexionBD.getConexion();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, idUsuario);

        ps.executeUpdate();
        ps.close();
        con.close();
    }
}
