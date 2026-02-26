package controladores;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelos.Incidencia;
import modelos.Usuario;
import servicios.IncidenciaServicio;

import java.io.IOException;
import java.util.List;

public class MainViewUsuario {

    private final IncidenciaServicio incidenciaServicio = new IncidenciaServicio();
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
    private TableColumn<Incidencia, String> colFechaAlta;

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
        colFechaAlta.setCellValueFactory(new PropertyValueFactory<>("fechaAlta"));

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

    //El usuario por defecto va a ver sus incidencias no solucionadas
    private void cargarIncidencias() {
        try {
            if (usuarioActual == null) {
                new Alert(Alert.AlertType.ERROR, "Error: Usuario no asignado a la vista.").showAndWait();
                return;
            }

            List<Incidencia> listaBase;

            if (filtroActual != null) {
                listaBase = incidenciaServicio.obtenerIncidenciasPorAutorYEstado(
                        usuarioActual.getIdUsuario(), filtroActual
                );
            } else {
                listaBase = incidenciaServicio.obtenerIncidenciasPorAutor(usuarioActual.getIdUsuario());
            }

            ObservableList<Incidencia> lista = FXCollections.observableArrayList(listaBase);
            tablaIncidencias.setItems(lista);

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar las incidencias: " + e.getMessage()).showAndWait();
        }
    }


    @FXML
    private void onRefrescar() {
        cargarIncidencias();
    }

    @FXML
    private void onCambiarFiltro(ActionEvent event) {
        MenuItem source = (MenuItem) event.getSource();
        Incidencia.Estado estadoFiltro = switch (source.getId()) {
            case "menuItemPendientes" -> Incidencia.Estado.PENDIENTE;
            case "menuItemEnProceso" -> Incidencia.Estado.EN_PROCESO;
            case "menuItemEspera" -> Incidencia.Estado.ESPERA;
            case "menuItemCerradas" -> Incidencia.Estado.CERRADA;
            default -> null;
        };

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
    private void agregarIncidencia() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/incidenciaNewForm.fxml"));
            Parent root = loader.load();

            IncidenciaForm controller = loader.getController();
            controller.setUsuarioActual(usuarioActual);

            Stage stage = new Stage();
            stage.setTitle("Nueva Incidencia");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarIncidencias();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar el formulario: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onModificarIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para modificar.").showAndWait();
            return;
        }

        if (seleccionada.getEstado() != Incidencia.Estado.PENDIENTE) {
            new Alert(Alert.AlertType.ERROR, "Solo puedes modificar incidencias en estado PENDIENTE.").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/incidenciaUpdateForm.fxml"));
            Parent root = loader.load();

            IncidenciaForm controller = loader.getController();
            controller.setIncidenciaParaEditar(seleccionada);
            controller.setUsuarioActual(usuarioActual);

            Stage stage = new Stage();
            stage.setTitle("Modificar Incidencia #" + seleccionada.getIdIncidencia());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarIncidencias();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar el formulario de edición: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onCancelarIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para cancelar.").showAndWait();
            return;
        }

        if (seleccionada.getEstado() == Incidencia.Estado.CERRADA) {
            new Alert(Alert.AlertType.INFORMATION, "La incidencia ya está cerrada.").showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Estás seguro de que deseas cancelar esta incidencia?", javafx.scene.control.ButtonType.YES, javafx.scene.control.ButtonType.NO);
        confirm.setTitle("Confirmar Cancelación");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.YES) {
                try {
                    incidenciaServicio.bajaIncidencia(seleccionada.getIdIncidencia());
                    new Alert(Alert.AlertType.INFORMATION, "Incidencia #" + seleccionada.getIdIncidencia() + " ha sido cancelada y marcada como inactiva.").showAndWait();
                    cargarIncidencias();
                } catch (Exception e) {
                    e.printStackTrace();
                    new Alert(Alert.AlertType.ERROR, "Error al cancelar la incidencia: " + e.getMessage()).showAndWait();
                }
            }
        });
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
            }

            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar la vista " + title + ": " + e.getMessage()).showAndWait();
        }
    }
}