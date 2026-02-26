package controladores;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import modelos.Incidencia;

public class ResolverIncidencia {

    private Incidencia incidencia;
    private Stage stage;
    private boolean guardado = false;
    private Incidencia.Estado nuevoEstado;
    private Incidencia.Prioridad nuevaPrioridad;
    private String comentario;

    @FXML
    private ComboBox<Incidencia.Estado> cmbEstado;
    @FXML
    private ComboBox<Incidencia.Prioridad> cmbPrioridad;
    @FXML
    private TextArea txtComentario;
    @FXML
    private Label lblTituloIncidencia;


    public void setIncidencia(Incidencia incidencia) {
        this.incidencia = incidencia;
        lblTituloIncidencia.setText("Actualizar Incidencia #" + incidencia.getIdIncidencia() + " - " + incidencia.getTitulo());

        cmbEstado.setItems(FXCollections.observableArrayList(Incidencia.Estado.values()));
        cmbPrioridad.setItems(FXCollections.observableArrayList(Incidencia.Prioridad.values()));

        cmbEstado.getSelectionModel().select(incidencia.getEstado());
        cmbPrioridad.getSelectionModel().select(incidencia.getPrioridad());
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }


    @FXML
    private void onGuardar() {
        if (cmbEstado.getSelectionModel().getSelectedItem() == null || cmbPrioridad.getSelectionModel().getSelectedItem() == null) {
            new Alert(Alert.AlertType.WARNING, "Debes seleccionar un estado y una prioridad.").showAndWait();
            return;
        }

        this.nuevoEstado = cmbEstado.getSelectionModel().getSelectedItem();
        this.nuevaPrioridad = cmbPrioridad.getSelectionModel().getSelectedItem();
        this.comentario = txtComentario.getText();

        this.guardado = true;
        this.stage.close();
    }

    @FXML
    private void onCancelar() {
        this.stage.close();
    }


    public boolean isGuardado() {
        return guardado;
    }

    public Incidencia.Estado getNuevoEstado() {
        return nuevoEstado;
    }

    public Incidencia.Prioridad getNuevaPrioridad() {
        return nuevaPrioridad;
    }

    public String getComentario() {
        return comentario;
    }
}