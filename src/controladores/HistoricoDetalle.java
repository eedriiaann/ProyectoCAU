package controladores;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import modelos.HistoricoResolucion;
import modelos.Incidencia;
import servicios.HistoricoResolucionServicio;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class HistoricoDetalle {

    private final HistoricoResolucionServicio historicoServicio = new HistoricoResolucionServicio();
    private Stage stage;

    @FXML
    private Label lblTituloIncidencia;
    @FXML
    private TableView<HistoricoResolucion> tablaHistorico;
    @FXML
    private TableColumn<HistoricoResolucion, String> colFechaCambio;
    @FXML
    private TableColumn<HistoricoResolucion, String> colTecnico;
    @FXML
    private TableColumn<HistoricoResolucion, String> colEstado;
    @FXML
    private TableColumn<HistoricoResolucion, String> colPrioridad;
    @FXML
    private TableColumn<HistoricoResolucion, String> colComentario;

    @FXML
    public void initialize() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");

        colComentario.setCellValueFactory(new PropertyValueFactory<>("comentario"));

        colFechaCambio.setCellValueFactory(data -> {
            return new ReadOnlyStringWrapper(data.getValue().getFechaCambio().format(formatter));
        });

        colTecnico.setCellValueFactory(data -> {
            String nombreCompleto = data.getValue().getTecnico().getNombre() + " " + data.getValue().getTecnico().getApellidos();
            return new ReadOnlyStringWrapper(nombreCompleto);
        });

        colEstado.setCellValueFactory(data -> {
            HistoricoResolucion h = data.getValue();

            String anterior;
            if (h.getEstadoAnterior() != null) {
                anterior = h.getEstadoAnterior().name();
            } else {
                anterior = "-";
            }

            String nuevo;
            if (h.getEstadoNuevo() != null) {
                nuevo = h.getEstadoNuevo().name();
            } else {
                nuevo = "-";
            }

            return new ReadOnlyStringWrapper(anterior + " -> " + nuevo);
        });

        colPrioridad.setCellValueFactory(data -> {
            HistoricoResolucion h = data.getValue();

            String anterior;
            if (h.getPrioridadAnterior() != null) {
                anterior = h.getPrioridadAnterior().name();
            } else {
                anterior = "-";
            }

            String nuevo;
            if (h.getPrioridadNueva() != null) {
                nuevo = h.getPrioridadNueva().name();
            } else {
                nuevo = "-";
            }

            return new ReadOnlyStringWrapper(anterior + " -> " + nuevo);
        });
    }

    public void setIncidencia(Incidencia incidencia) {
        lblTituloIncidencia.setText("Histórico de Incidencia #" + incidencia.getIdIncidencia() + " - " + incidencia.getTitulo());

        try {
            tablaHistorico.setItems(
                    FXCollections.observableArrayList(
                            historicoServicio.obtenerPorIncidencia(incidencia.getIdIncidencia())
                    )
            );
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar el histórico: " + e.getMessage()).showAndWait();
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void onCerrar() {
        if (this.stage != null) {
            this.stage.close();
        }
    }
}