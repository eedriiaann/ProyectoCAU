package servicios;

import dao.HistoricoResolucionDao;
import dao.IncidenciaDao;
import modelos.HistoricoResolucion;
import modelos.Incidencia;
import modelos.Usuario;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class HistoricoResolucionServicio {

    private IncidenciaDao incidenciaDao = new IncidenciaDao();
    private HistoricoResolucionDao historicoDao = new HistoricoResolucionDao();

    public List<HistoricoResolucion> obtenerPorIncidencia(int idIncidencia) throws SQLException {
        return historicoDao.obtenerPorIncidencia(idIncidencia);
    }

    public void registrarHistorico(int idIncidencia, Incidencia.Estado estadoAnterior, Incidencia.Prioridad prioridadAnterior, String comentario, int idTecnico) throws SQLException {

        Incidencia incidenciaActual = incidenciaDao.obtenerPorId(idIncidencia);

        Usuario tecnico = new Usuario();
        tecnico.setIdUsuario(idTecnico);

        Incidencia incidencia = new Incidencia();
        incidencia.setIdIncidencia(idIncidencia);

        HistoricoResolucion historico = new HistoricoResolucion();
        historico.setIncidencia(incidencia);
        historico.setTecnico(tecnico);
        historico.setFechaCambio(LocalDateTime.now());
        historico.setEstadoAnterior(estadoAnterior);
        historico.setEstadoNuevo(incidenciaActual.getEstado());
        historico.setPrioridadAnterior(prioridadAnterior);
        historico.setPrioridadNueva(incidenciaActual.getPrioridad());
        historico.setComentario(comentario);

        historicoDao.crearRegistro(historico);
    }

    public void actualizarIncidencia(Incidencia incidencia, Incidencia.Estado nuevoEstado, Incidencia.Prioridad nuevaPrioridad, String comentario, Usuario tecnico) throws Exception {

        Incidencia.Estado estadoAnterior = incidencia.getEstado();
        Incidencia.Prioridad prioridadAnterior = incidencia.getPrioridad();

        incidenciaDao.actualizarEstadoYPrioridad(incidencia, nuevoEstado, nuevaPrioridad);

        HistoricoResolucion historico = new HistoricoResolucion();
        historico.setIncidencia(incidencia);
        historico.setTecnico(tecnico);
        historico.setFechaCambio(LocalDateTime.now());

        historico.setEstadoAnterior(estadoAnterior);
        historico.setEstadoNuevo(nuevoEstado);

        historico.setPrioridadAnterior(prioridadAnterior);
        historico.setPrioridadNueva(nuevaPrioridad);

        historico.setComentario(comentario);
        historicoDao.crearRegistro(historico);
    }

    public HistoricoResolucion obtenerUltimaResolucion(int idIncidencia) {
        try {
            return historicoDao.obtenerUltimaPorIncidencia(idIncidencia);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
