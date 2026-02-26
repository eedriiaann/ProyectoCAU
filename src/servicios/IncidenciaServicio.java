package servicios;

import dao.HistoricoResolucionDao;
import dao.IncidenciaDao;
import modelos.HistoricoResolucion;
import modelos.Incidencia;
import modelos.Usuario;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class IncidenciaServicio {

    private IncidenciaDao incidenciaDao = new IncidenciaDao();
    private HistoricoResolucionDao historicoDao = new HistoricoResolucionDao();

    public Incidencia crearIncidencia(String titulo, String descripcion, Usuario autor, Incidencia.Prioridad prioridad) throws SQLException {
        Incidencia incidencia = new Incidencia(titulo, descripcion, autor, prioridad);
        incidencia.setEstado(Incidencia.Estado.PENDIENTE);
        incidencia.setActiva(true);
        incidenciaDao.crear(incidencia);
        return incidencia;
    }

    public void modificarIncidencia(Incidencia incidencia) throws SQLException {
        incidenciaDao.actualizar(incidencia);
    }

    public List<Incidencia> obtenerIncidenciasPorAutor(int idAutor) throws Exception {
        return incidenciaDao.obtenerIncidenciasPorUsuario(idAutor);
    }

    public List<Incidencia> obtenerIncidenciasPorAutorYEstado(int idAutor, Incidencia.Estado estado) throws Exception {
        return incidenciaDao.obtenerPorAutorYEstado(idAutor, estado);
    }

    //Metodo de los tecnicos para tomar incidencias
    public void tomarIncidencia(Incidencia incidencia, Usuario tecnico) throws Exception {
        //Verificacion para que no pueda tomar una incidencia ya asignada (Cosa que no deberia de pasar porque solo pueden ver incidencias ya tomadas o pendientes de tomar, no de otros tecnicos)
        if (incidencia.getTecnicoAsignado() != null) {
            throw new Exception("La incidencia ya está asignada a otro técnico.");
        }

        Incidencia.Estado estadoAnterior = incidencia.getEstado();

        incidenciaDao.asignarTecnicoYIniciar(incidencia.getIdIncidencia(), tecnico.getIdUsuario());

        registrarHistoricoSimple(incidencia.getIdIncidencia(), estadoAnterior, Incidencia.Estado.EN_PROCESO, incidencia.getPrioridad(), incidencia.getPrioridad(), "Incidencia tomada y asignada por el técnico.", tecnico);
    }

    //Metodo para el admin para asignar tecnicos a incidencias
    public void asignarIncidenciaYAbrir(Incidencia incidencia, Usuario tecnico) throws Exception {
        Incidencia.Estado estadoAnterior = incidencia.getEstado();
        Usuario tecnicoAnterior = incidencia.getTecnicoAsignado();

        Incidencia.Estado nuevoEstado = (estadoAnterior == Incidencia.Estado.PENDIENTE || estadoAnterior == Incidencia.Estado.ESPERA) ? Incidencia.Estado.EN_PROCESO : estadoAnterior;

        incidenciaDao.asignarTecnico(incidencia.getIdIncidencia(), tecnico.getIdUsuario(), nuevoEstado);

        String comentario = "Incidencia asignada al técnico " + tecnico.getNombre() + ".";

        if (tecnicoAnterior != null) {
            comentario = "Reasignación de " + tecnicoAnterior.getNombre() + " a " + tecnico.getNombre() + ". " + comentario;
        }
    }

    //MEtodo para que el
    public List<Incidencia> obtenerIncidenciasParaTecnico(int idTecnico, Incidencia.Estado filtroEstado) throws SQLException {
        List<Incidencia> incidencias = incidenciaDao.obtenerIncidenciasParaTecnico(idTecnico, filtroEstado);

        if (filtroEstado == null) {
            return incidencias;
        }
        //Esta movida transforma la lista en un stream que va comparando las incidencias por estado y las mete en una lista nueva
        return incidencias.stream().filter(incidencia -> incidencia.getEstado() == filtroEstado).collect(Collectors.toList());
    }

    //El metodo de cerrado y abierto
    public void cerrarOReabrirIncidencia(Incidencia incidencia, Usuario tecnico, String comentarioResolucion) throws Exception {
        Incidencia.Estado estadoAnterior = incidencia.getEstado();
        Incidencia.Estado nuevoEstado;
        String comentario;

        if (estadoAnterior == Incidencia.Estado.CERRADA) {
            nuevoEstado = Incidencia.Estado.EN_PROCESO;
            //Este if es para que en caso de que el tecnico no ponga razon de reapertura, en el historico se guarde un mensaje por defecto
            if (comentarioResolucion == null || comentarioResolucion.trim().isEmpty()) {
                comentario = "Incidencia reabierta por el técnico.";
            } else {
                comentario = "Incidencia reabierta: " + comentarioResolucion;
            }

            //La reabre
            incidenciaDao.reabrirIncidencia(incidencia.getIdIncidencia(), nuevoEstado);

            //Quita la fecha fin porque si la incidencia se reabre es porque el error asumo que no se ha solucionado
            incidencia.setFechaFin(null);
        } else {
            //Esto es para verificar que el tecnico al solucionar una incidencia ha puesto un comentario
            if (comentarioResolucion == null || comentarioResolucion.trim().isEmpty()) {
                throw new Exception("Es obligatorio proporcionar un comentario de resolución al solucionar la incidencia.");
            }

            nuevoEstado = Incidencia.Estado.CERRADA;
            LocalDateTime fechaFin = LocalDateTime.now();
            comentario = "Solución: " + comentarioResolucion;

            incidenciaDao.cerrarIncidencia(incidencia.getIdIncidencia(), nuevoEstado, Timestamp.valueOf(fechaFin));
            incidenciaDao.darDeBaja(incidencia.getIdIncidencia());
            incidencia.setFechaFin(fechaFin);
        }

        incidencia.setEstado(nuevoEstado);

        registrarHistoricoSimple(incidencia.getIdIncidencia(), estadoAnterior, nuevoEstado, incidencia.getPrioridad(), incidencia.getPrioridad(), comentario, tecnico);
    }

    //El tecnico al eliminarla la pone como salucionada
    public void bajaIncidencia(int idIncidencia) throws Exception {
        incidenciaDao.darDeBaja(idIncidencia);
    }

    private void registrarHistoricoSimple(int idIncidencia, Incidencia.Estado estadoAnt, Incidencia.Estado estadoNuevo, Incidencia.Prioridad prioridadAnt, Incidencia.Prioridad prioridadNuevo, String comentario, Usuario tecnico) throws SQLException {

        Incidencia incidencia = new Incidencia();
        incidencia.setIdIncidencia(idIncidencia);

        HistoricoResolucion historico = new HistoricoResolucion();
        historico.setIncidencia(incidencia);
        historico.setTecnico(tecnico);
        historico.setFechaCambio(LocalDateTime.now());
        historico.setEstadoAnterior(estadoAnt);
        historico.setEstadoNuevo(estadoNuevo);
        historico.setPrioridadAnterior(prioridadAnt);
        historico.setPrioridadNueva(prioridadNuevo);
        historico.setComentario(comentario);

        historicoDao.crearRegistro(historico);
    }
}
