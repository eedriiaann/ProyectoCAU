package controladores;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import modelos.Incidencia;
import modelos.Usuario;
import servicios.HistoricoResolucionServicio;
import servicios.IncidenciaServicio;

public class AsignarTecnico {

    private Incidencia incidenciaActual;
    private Usuario adminUsuario;
    private boolean asignacionExitosa = false;
    private final IncidenciaServicio incidenciaServicio = new IncidenciaServicio();
    private final HistoricoResolucionServicio historicoServicio = new HistoricoResolucionServicio();

    @FXML
    private Label lblIncidenciaTitulo;
    @FXML
    private ComboBox<Usuario> cbTecnicos;

    public void setIncidenciaActual(Incidencia incidencia) {
        this.incidenciaActual = incidencia;
        lblIncidenciaTitulo.setText("Incidencia #" + incidencia.getIdIncidencia() + ": " + incidencia.getTitulo());

        if (incidencia.getTecnicoAsignado() != null) {
            cbTecnicos.getSelectionModel().select(incidencia.getTecnicoAsignado());
        }
    }

    public void setTecnicos(ObservableList<Usuario> tecnicos) {
        cbTecnicos.setItems(tecnicos);
    }

    public void setAdminUsuario(Usuario admin) {
        this.adminUsuario = admin;
    }

    public boolean isAsignacionExitosa() {
        return asignacionExitosa;
    }

    @FXML
    private void onAsignar() {
        Usuario tecnicoSeleccionado = cbTecnicos.getSelectionModel().getSelectedItem();

        if (tecnicoSeleccionado == null) {
            new Alert(Alert.AlertType.ERROR, "Debes seleccionar un técnico para asignar la incidencia.").showAndWait();
            return;
        }

        try {
            incidenciaServicio.asignarIncidenciaYAbrir(incidenciaActual, tecnicoSeleccionado);

            String comentario = "Asignación del técnico: " + tecnicoSeleccionado.toString();
            historicoServicio.registrarHistorico(
                    incidenciaActual.getIdIncidencia(),
                    incidenciaActual.getEstado(),
                    incidenciaActual.getPrioridad(),
                    comentario,
                    adminUsuario.getIdUsuario()
            );

            asignacionExitosa = true;
            new Alert(Alert.AlertType.INFORMATION, "Incidencia #" + incidenciaActual.getIdIncidencia() + " asignada a " + tecnicoSeleccionado.getNombre() + ". Estado cambiado a EN_PROCESO.").showAndWait();

            onCancelar();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al asignar el técnico: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        Stage stage = (Stage) cbTecnicos.getScene().getWindow();
        stage.close();
    }
}