package controladores;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import modelos.HistoricoResolucion;
import modelos.Incidencia;
import servicios.HistoricoResolucionServicio;

import java.time.format.DateTimeFormatter;

public class IncidenciaDetalle {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private HistoricoResolucionServicio historicoServicio = new HistoricoResolucionServicio();
    @FXML
    private Label lblId;
    @FXML
    private Label lblTitulo;
    @FXML
    private TextArea lblDescripcion;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblPrioridad;
    @FXML
    private Label lblAutor;
    @FXML
    private Label lblTecnicoAsignado;
    @FXML
    private Label lblFechaAlta;
    @FXML
    private Label lblFechaInicio;
    @FXML
    private Label lblFechaFin;
    @FXML
    private TextArea txtSolucion;


    public void setIncidencia(Incidencia incidencia) {
        if (incidencia != null) {
            lblId.setText(String.valueOf(incidencia.getIdIncidencia()));
            lblTitulo.setText(incidencia.getTitulo());
            lblDescripcion.setText(incidencia.getDescripcion());
            lblEstado.setText(incidencia.getEstado().toString());
            lblPrioridad.setText(incidencia.getPrioridad().toString());

            // Autor
            if (incidencia.getAutor() != null) {
                lblAutor.setText(incidencia.getAutor().getNombre() + " " + incidencia.getAutor().getApellidos());
            } else {
                lblAutor.setText("N/A");
            }

            // Técnico asignado
            if (incidencia.getTecnicoAsignado() != null) {
                lblTecnicoAsignado.setText(incidencia.getTecnicoAsignado().getNombre() + " " + incidencia.getTecnicoAsignado().getApellidos());
            } else {
                lblTecnicoAsignado.setText("Pendiente de asignación");
            }

            // Fechas
            if (incidencia.getFechaAlta() != null) {
                lblFechaAlta.setText(incidencia.getFechaAlta().format(FORMATTER));
            } else {
                lblFechaAlta.setText("N/A");
            }

            if (incidencia.getFechaInicio() != null) {
                lblFechaInicio.setText(incidencia.getFechaInicio().format(FORMATTER));
            } else {
                lblFechaInicio.setText("N/A");
            }

            if (incidencia.getFechaFin() != null) {
                lblFechaFin.setText(incidencia.getFechaFin().format(FORMATTER));
            } else {
                lblFechaFin.setText("N/A");
            }

            // Solución
            if (!incidencia.isActiva()) {
                HistoricoResolucion historico = historicoServicio.obtenerUltimaResolucion(incidencia.getIdIncidencia());
                if (historico != null && historico.getComentario() != null && !historico.getComentario().isEmpty()) {
                    txtSolucion.setText(historico.getComentario());
                } else {
                    txtSolucion.setText("Sin comentario de solución.");
                }
            } else {
                txtSolucion.setText("");
            }
        }
    }


    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblId.getScene().getWindow();
        stage.close();
    }
}