package controladores;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modelos.Incidencia;
import modelos.Usuario;
import servicios.IncidenciaServicio;

public class IncidenciaForm {

    private final IncidenciaServicio servicio = new IncidenciaServicio();
    private Incidencia incidenciaActual;
    private Usuario usuarioActual;

    @FXML
    private TextField txtTitulo;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private ComboBox<Incidencia.Prioridad> cbPrioridad;
    @FXML
    private Button btnCrear;

    @FXML
    public void initialize() {
        cbPrioridad.getItems().setAll(Incidencia.Prioridad.values());
        cbPrioridad.getSelectionModel().select(Incidencia.Prioridad.MEDIA);
    }


    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    public void setIncidenciaParaEditar(Incidencia incidencia) {
        this.incidenciaActual = incidencia;
        txtTitulo.setText(incidencia.getTitulo());
        txtDescripcion.setText(incidencia.getDescripcion());
        cbPrioridad.setValue(incidencia.getPrioridad());
    }

    @FXML
    private void crearIncidencia() {
        try {
            String titulo = txtTitulo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            Incidencia.Prioridad prioridad = cbPrioridad.getValue();

            if (titulo.isEmpty() || descripcion.isEmpty()) {
                mostrarAlerta("Faltan datos", "Rellena todos los campos", Alert.AlertType.WARNING);
                return;
            }

            if (usuarioActual == null) {
                mostrarAlerta("Usuario no válido", "El usuario actual no está definido", Alert.AlertType.ERROR);
                return;
            }

            servicio.crearIncidencia(titulo, descripcion, usuarioActual, prioridad);

            mostrarAlerta("Éxito", "Incidencia creada correctamente", Alert.AlertType.INFORMATION);
            limpiarFormulario();

        } catch (Exception e) {
            mostrarAlerta("Error", e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void onGuardar() {
        if (txtTitulo.getText().trim().isEmpty() || txtDescripcion.getText().trim().isEmpty()) {
            mostrarAlerta("Error de Validación", "El título y la descripción no pueden estar vacíos.", Alert.AlertType.ERROR);
            return;
        }

        try {
            if (incidenciaActual != null) {
                // MODO EDICIÓN
                actualizarIncidenciaExistente();
                mostrarAlerta("Éxito", "Incidencia #" + incidenciaActual.getIdIncidencia() + " modificada con éxito.", Alert.AlertType.INFORMATION);
            } else {
                // MODO CREACIÓN
                persistirNuevaIncidencia();
                mostrarAlerta("Éxito", "Nueva incidencia creada correctamente.", Alert.AlertType.INFORMATION);
            }

            ((Stage) txtTitulo.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al guardar la incidencia: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    private void persistirNuevaIncidencia() throws Exception {
        String titulo = txtTitulo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        Incidencia.Prioridad prioridad = cbPrioridad.getValue();

        if (usuarioActual == null) {
            throw new Exception("El usuario actual no está definido.");
        }

        servicio.crearIncidencia(titulo, descripcion, usuarioActual, prioridad);
        limpiarFormulario();
    }

    private void actualizarIncidenciaExistente() throws Exception {
        incidenciaActual.setTitulo(txtTitulo.getText().trim());
        incidenciaActual.setDescripcion(txtDescripcion.getText().trim());
        incidenciaActual.setPrioridad(cbPrioridad.getValue());

        servicio.modificarIncidencia(incidenciaActual);
    }

    private void limpiarFormulario() {
        txtTitulo.clear();
        txtDescripcion.clear();
        cbPrioridad.getSelectionModel().select(Incidencia.Prioridad.MEDIA);
    }

    private void mostrarAlerta(String titulo, String contenido, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}