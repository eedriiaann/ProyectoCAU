package servicios;

import dao.UsuarioDao;
import modelos.Usuario;

import java.sql.SQLException;
import java.util.List;

public class UsuarioServicio {
    private UsuarioDao dao = new UsuarioDao();

    public Usuario autenticar(String email, String password) throws SQLException {
        return dao.autenticar(email, password);
    }

    public List<Usuario> obtenerTodos(String filtro) throws SQLException {
        return dao.obtenerTodos(filtro);
    }

    public void crearUsuario(Usuario u) throws SQLException {
        dao.crearUsuario(u);
    }

    public void modificarUsuario(Usuario u) throws SQLException {
        dao.modificarUsuario(u);
    }

    public void borrarUsuario(int id) throws SQLException {
        dao.borrarUsuario(id);
    }
}
