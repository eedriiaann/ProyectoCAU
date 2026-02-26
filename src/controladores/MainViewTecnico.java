package controladores;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelos.Incidencia;
import modelos.Usuario;
import servicios.HistoricoResolucionServicio;
import servicios.IncidenciaServicio;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainViewTecnico {

    private final IncidenciaServicio incidenciaServicio = new IncidenciaServicio();
    private final HistoricoResolucionServicio historicoSevicio = new HistoricoResolucionServicio();
    private Usuario usuarioActual;
    private Incidencia.Estado filtroActual = null;

    @FXML
    private TableView<Incidencia> tablaIncidencias;
    @FXML
    private TableColumn<Incidencia, Integer> colId;
    @FXML
    private TableColumn<Incidencia, String> colTitulo;
    @FXML
    private TableColumn<Incidencia, String> colEstado;
    @FXML
    private TableColumn<Incidencia, String> colPrioridad;
    @FXML
    private TableColumn<Incidencia, String> colTecnico;
    @FXML
    private TableColumn<Incidencia, String> colAutor;
    @FXML
    private TableColumn<Incidencia, String> colFechaAlta;
    @FXML
    private TableColumn<Incidencia, String> colSolucionada;
    @FXML
    private Button btnSolucionar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnModificar;
    @FXML
    private Button btnCerrarReabrir;
    @FXML
    private MenuItem menuItemTodas;
    @FXML
    private MenuItem menuItemPendientes;
    @FXML
    private MenuItem menuItemEnProceso;
    @FXML
    private MenuItem menuItemEspera;
    @FXML
    private MenuItem menuItemCerradas;

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        cargarIncidencias();
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idIncidencia"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrioridad.setCellValueFactory(new PropertyValueFactory<>("prioridad"));
        colTecnico.setCellValueFactory(new PropertyValueFactory<>("tecnicoAsignadoNombre"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autorNombre"));
        colFechaAlta.setCellValueFactory(new PropertyValueFactory<>("fechaAlta"));

        //Esto es para que el tecnico diferencie las incidencias solucionadas y no solucionadas
        colSolucionada.setCellValueFactory(cellData -> {
            boolean activa = cellData.getValue().isActiva();
            String estadoTexto;
            if (activa) {
                estadoTexto = "Sin solucionar";
            } else {
                estadoTexto = "Solucionada";
            }
            //Uso el SimpleStringProperty para no tener que recargar todo cada vez que se soluciona una incidecnia
            return new SimpleStringProperty(estadoTexto);
        });

        //Doble click para ver detalles de la incidencia
        tablaIncidencias.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    mostrarIncidenciaView(seleccionada, "/vistas/IncidenciaDetalle.fxml", "Detalles");
                }
            }
        });
    }


    private void cargarIncidencias() {
        try {
            if (usuarioActual == null) {
                new Alert(Alert.AlertType.ERROR, "Error de sesión: Usuario no asignado.").showAndWait();
                return;
            }

            List<Incidencia> listaBase = incidenciaServicio.obtenerIncidenciasParaTecnico(usuarioActual.getIdUsuario(), filtroActual);

            ObservableList<Incidencia> lista = FXCollections.observableArrayList(listaBase);
            tablaIncidencias.setItems(lista);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar las incidencias: " + e.getMessage()).showAndWait();
        }
    }


    @FXML
    private void onSolucionarIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();
        cerrarIncidencia(seleccionada, "Solucionar");
    }

    @FXML
    private void onEliminarIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();
        cerrarIncidencia(seleccionada, "Eliminar");
    }

    private void cerrarIncidencia(Incidencia incidencia, String tipoAccion) {
        if (incidencia == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia primero para " + tipoAccion.toLowerCase() + ".").showAndWait();
            return;
        }

        if (usuarioActual == null) {
            new Alert(Alert.AlertType.ERROR, "Error de sesión: Usuario no asignado.").showAndWait();
            return;
        }

        if (incidencia.getEstado() == Incidencia.Estado.CERRADA) {
            new Alert(Alert.AlertType.INFORMATION, "La incidencia #" + incidencia.getIdIncidencia() + " ya está CERRADA.").showAndWait();
            return;
        }

        if (incidencia.getTecnicoAsignado() == null || incidencia.getTecnicoAsignado().getIdUsuario() != usuarioActual.getIdUsuario()) {
            new Alert(Alert.AlertType.ERROR, "Solo puedes " + tipoAccion.toLowerCase() + " una incidencia que te haya sido asignada.").showAndWait();
            return;
        }

        try {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Confirmar Cierre y Comentar");
            dialog.setHeaderText(tipoAccion + " Incidencia #" + incidencia.getIdIncidencia());
            dialog.setContentText("Introduce el comentario de JUSTIFICACIÓN: ");

            Optional<String> result = dialog.showAndWait();

            if (result.isPresent()) {
                String comentario = result.get().trim();

                if (comentario.isEmpty()) {
                    new Alert(Alert.AlertType.ERROR, "El comentario de justificación es OBLIGATORIO para " + tipoAccion.toLowerCase() + " la incidencia.").showAndWait();
                    return;
                }


                incidenciaServicio.cerrarOReabrirIncidencia(incidencia, usuarioActual, comentario);

                String mensajeExito;
                if (tipoAccion.equals("Solucionar")) {
                    mensajeExito = "solucionada";
                } else {
                    mensajeExito = "eliminada/cancelada";
                }

                cargarIncidencias();
                new Alert(Alert.AlertType.INFORMATION, "Incidencia #" + incidencia.getIdIncidencia() + " " + mensajeExito + " exitosamente.").showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al " + tipoAccion.toLowerCase() + " la incidencia: " + e.getMessage()).showAndWait();
        }
    }


    @FXML
    private void onRefrescar() {
        cargarIncidencias();
    }

    @FXML
    private void onCambiarFiltro(ActionEvent event) {
        MenuItem source = (MenuItem) event.getSource();
        Incidencia.Estado estadoFiltro;

        switch (source.getId()) {
            case "menuItemPendientes":
                estadoFiltro = Incidencia.Estado.PENDIENTE;
                break;
            case "menuItemEnProceso":
                estadoFiltro = Incidencia.Estado.EN_PROCESO;
                break;
            case "menuItemEspera":
                estadoFiltro = Incidencia.Estado.ESPERA;
                break;
            case "menuItemCerradas":
                estadoFiltro = Incidencia.Estado.CERRADA;
                break;
            case "menuItemTodas":
            default:
                estadoFiltro = null;
                break;
        }

        this.filtroActual = estadoFiltro;
        cargarIncidencias();
    }

    @FXML
    private void onVerDetalles() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia primero.").showAndWait();
            return;
        }

        mostrarIncidenciaView(seleccionada, "/vistas/IncidenciaDetalle.fxml", "Detalles");
    }

    @FXML
    private void onVerHistorico() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para ver su histórico.").showAndWait();
            return;
        }

        mostrarIncidenciaView(seleccionada, "/vistas/HistoricoDetalle.fxml", "Histórico");
    }

    @FXML
    private void onTomarIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (usuarioActual == null) {
            new Alert(Alert.AlertType.ERROR, "Error interno: El usuario actual no ha sido asignado correctamente.").showAndWait();
            return;
        }

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia primero.").showAndWait();
            return;
        }

        if (seleccionada.getTecnicoAsignado() != null) {
            new Alert(Alert.AlertType.INFORMATION, "Esta incidencia ya está siendo gestionada por " + seleccionada.getTecnicoAsignado().getNombre() + ".").showAndWait();
            return;
        }

        try {
            incidenciaServicio.tomarIncidencia(seleccionada, usuarioActual);
            new Alert(Alert.AlertType.INFORMATION, "Incidencia #" + seleccionada.getIdIncidencia() + " tomada. Estado actualizado a EN_PROCESO.").showAndWait();
            cargarIncidencias();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al tomar la incidencia: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onModificarIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para modificar.").showAndWait();
            return;
        }

        if (usuarioActual == null) {
            new Alert(Alert.AlertType.ERROR, "Error de sesión: Usuario no asignado.").showAndWait();
            return;
        }

        if (seleccionada.getEstado() == Incidencia.Estado.CERRADA) {
            new Alert(Alert.AlertType.ERROR, "No puedes modificar una incidencia que ya está CERRADA. Primero debes reabrirla.").showAndWait();
            return;
        }

        if (seleccionada.getTecnicoAsignado() == null || seleccionada.getTecnicoAsignado().getIdUsuario() != usuarioActual.getIdUsuario()) {
            new Alert(Alert.AlertType.ERROR, "Solo puedes modificar la incidencia que te haya sido asignada.").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/resolverIncidencia.fxml"));
            Parent root = loader.load();

            ResolverIncidencia controller = loader.getController();

            Stage resolverStage = new Stage();
            resolverStage.setTitle("Modificar Incidencia # " + seleccionada.getIdIncidencia());
            resolverStage.initModality(Modality.APPLICATION_MODAL);
            resolverStage.setScene(new Scene(root));

            controller.setIncidencia(seleccionada);
            controller.setStage(resolverStage);

            resolverStage.showAndWait();

            if (controller.isGuardado()) {
                Incidencia.Estado nuevoEstado = controller.getNuevoEstado();
                Incidencia.Prioridad nuevaPrioridad = controller.getNuevaPrioridad();
                String comentario = controller.getComentario();

                historicoSevicio.actualizarIncidencia(seleccionada, nuevoEstado, nuevaPrioridad, comentario, usuarioActual);

                cargarIncidencias();
                new Alert(Alert.AlertType.INFORMATION, "Incidencia modificada y registrada en el histórico.").showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al actualizar la incidencia: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onReabrirIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para reabrir.").showAndWait();
            return;
        }

        if (usuarioActual == null) {
            new Alert(Alert.AlertType.ERROR, "Error de sesión: Usuario no asignado.").showAndWait();
            return;
        }

        if (seleccionada.getEstado() != Incidencia.Estado.CERRADA) {
            new Alert(Alert.AlertType.ERROR, "Solo puedes reabrir una incidencia que esté CERRADA. Estado actual: " + seleccionada.getEstado().name()).showAndWait();
            return;
        }

        if (seleccionada.getTecnicoAsignado() == null || seleccionada.getTecnicoAsignado().getIdUsuario() != usuarioActual.getIdUsuario()) {
            new Alert(Alert.AlertType.ERROR, "Solo puedes reabrir una incidencia que te haya sido asignada.").showAndWait();
            return;
        }

        try {
            String accion = "Reabrir";
            String promptText = "Introduce un comentario de reapertura:";

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Confirmar y Comentar Reapertura");
            dialog.setHeaderText(accion + " Incidencia #" + seleccionada.getIdIncidencia());
            dialog.setContentText(promptText);

            Optional<String> result = dialog.showAndWait();

            if (result.isPresent()) {
                String comentario = result.get().trim();

                incidenciaServicio.cerrarOReabrirIncidencia(seleccionada, usuarioActual, comentario);

                cargarIncidencias();
                new Alert(Alert.AlertType.INFORMATION, "Incidencia reabierta exitosamente.").showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al reabrir la incidencia: " + e.getMessage()).showAndWait();
        }
    }


    private void mostrarIncidenciaView(Incidencia incidencia, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title + " de Incidencia #" + incidencia.getIdIncidencia());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            if (loader.getController() instanceof IncidenciaDetalle) {
                ((IncidenciaDetalle) loader.getController()).setIncidencia(incidencia);
            } else if (loader.getController() instanceof HistoricoDetalle) {
                ((HistoricoDetalle) loader.getController()).setIncidencia(incidencia);
            }

            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar la vista " + title + ": " + e.getMessage()).showAndWait();
        }
    }
}