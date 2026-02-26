package controladores;

import dao.IncidenciaDao;
import dao.UsuarioDao;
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
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainViewAdministrador {

    private final IncidenciaDao incidenciaDao = new IncidenciaDao();
    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final IncidenciaServicio incidenciaServicio = new IncidenciaServicio();
    private final HistoricoResolucionServicio historicoServicio = new HistoricoResolucionServicio();

    private Usuario usuarioActual;
    private String filtroActual = "Todas";
    private ObservableList<Incidencia> listaIncidencias;

    @FXML
    private TableView<Incidencia> tablaIncidencias;
    @FXML
    private TableColumn<Incidencia, Integer> colId;
    @FXML
    private TableColumn<Incidencia, String> colTitulo;
    @FXML
    private TableColumn<Incidencia, Incidencia.Estado> colEstado;
    @FXML
    private TableColumn<Incidencia, Incidencia.Prioridad> colPrioridad;
    @FXML
    private TableColumn<Incidencia, String> colTecnico;
    @FXML
    private TableColumn<Incidencia, String> colAutor;
    @FXML
    private TableColumn<Incidencia, String> colFechaAlta;
    @FXML
    private Button btnCerrarReabrir;
    @FXML
    private Button btnAsignarTecnico;
    @FXML
    private Button btnEliminarCerradas;


    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        cargarIncidencias();
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idIncidencia"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrioridad.setCellValueFactory(new PropertyValueFactory<>("prioridad"));
        colTecnico.setCellValueFactory(new PropertyValueFactory<>("tecnicoAsignadoNombre"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autorNombre"));
        colFechaAlta.setCellValueFactory(new PropertyValueFactory<>("fechaAlta"));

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
            List<Incidencia> listaBase = incidenciaDao.obtenerTodasIncidenciasAdmin();
            List<Incidencia> listaFiltrada = new ArrayList<>();
            for (Incidencia i : listaBase) {
                if (filtroActual.equals("Todas") || i.getEstado().name().equals(filtroActual)) {
                    listaFiltrada.add(i);
                }
            }

            listaIncidencias = FXCollections.observableArrayList(listaFiltrada);
            tablaIncidencias.setItems(listaIncidencias);
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar las incidencias: " + e.getMessage()).showAndWait();
        }
    }


    @FXML
    private void onGestionarUsuarios() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/usuarioGestion.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Gestión de Usuarios y Técnicos");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar la vista de Gestión de Usuarios: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onAsignarTecnico() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para asignarla a un técnico.").showAndWait();
            return;
        }

        if (seleccionada.getEstado() == Incidencia.Estado.CERRADA) {
            new Alert(Alert.AlertType.ERROR, "No se puede asignar un técnico a una incidencia CERRADA.").showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/AsignarTecnico.fxml"));
            Parent root = loader.load();

            AsignarTecnico controller = loader.getController();

            List<Usuario> tecnicos = usuarioDao.obtenerTecnicos();

            controller.setTecnicos(FXCollections.observableArrayList(tecnicos));
            controller.setIncidenciaActual(seleccionada);
            controller.setAdminUsuario(usuarioActual);

            Stage stage = new Stage();
            stage.setTitle("Asignar Técnico a Incidencia #" + seleccionada.getIdIncidencia());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controller.isAsignacionExitosa()) {
                cargarIncidencias();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al cargar la vista de asignación de técnico: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onEliminarIncidenciasCerradas() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación Masiva");
        confirmacion.setHeaderText("Eliminar Incidencias Cerradas");
        confirmacion.setContentText("¿Está seguro de que desea **ELIMINAR PERMANENTEMENTE** (marcar como inactiva) TODAS las incidencias que están en estado 'Cerrada'? Esta acción es irreversible.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                incidenciaDao.eliminarHistoricosDeIncidenciasCerradas();
                int count = incidenciaDao.eliminarIncidenciasCerradas();
                cargarIncidencias();

                Alert exito = new Alert(Alert.AlertType.INFORMATION);
                exito.setTitle("Éxito de la Operación");
                exito.setHeaderText(null);
                exito.setContentText(count + " incidencias cerradas han sido eliminadas de la base de datos.");
                exito.showAndWait();
            } catch (SQLException e) {
                new Alert(Alert.AlertType.ERROR, "Error de Base de Datos al intentar eliminar: " + e.getMessage()).showAndWait();
                e.printStackTrace();
            }
        }
    }


    @FXML
    private void onRefrescar() {
        cargarIncidencias();
    }

    @FXML
    private void onCambiarFiltro(ActionEvent event) {
        MenuItem source = (MenuItem) event.getSource();

        switch (source.getId()) {
            case "menuItemTodas":
                this.filtroActual = "Todas";
                break;
            case "menuItemPendientes":
                this.filtroActual = "PENDIENTE";
                break;
            case "menuItemEnProceso":
                this.filtroActual = "EN_PROCESO";
                break;
            case "menuItemEspera":
                this.filtroActual = "ESPERA";
                break;
            case "menuItemCerradas":
                this.filtroActual = "CERRADA";
                break;
            default:
                this.filtroActual = "Todas";
                break;
        }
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
    private void onCerrarReabrirIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para cambiar su estado (Cerrar/Reabrir).").showAndWait();
            return;
        }

        String accion;
        if (seleccionada.getEstado() == Incidencia.Estado.CERRADA) {
            accion = "Reabrir";
        } else {
            accion = "Solucionar";
        }

        String texto;
        if (accion.equals("Solucionar")) {
            texto = "Introduce el comentario de justificación:";
        } else {
            texto = "Introduce un comentario de reapertura:";
        }

        if (seleccionada.getTecnicoAsignado() == null || seleccionada.getTecnicoAsignado().getIdUsuario() != usuarioActual.getIdUsuario()) {
            new Alert(Alert.AlertType.ERROR, "Tienes que asignarte la incidencia a ti mismo primero.").showAndWait();
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Confirmar y Comentar " + accion);
        dialog.setHeaderText(accion + " Incidencia #" + seleccionada.getIdIncidencia());
        dialog.setContentText(texto);

        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            String comentario = result.get().trim();

            if (accion.equals("Solucionar") && comentario.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "El comentario de justificación es obligatorio para cerrar la incidencia.").showAndWait();
                return;
            }

            try {
                incidenciaServicio.cerrarOReabrirIncidencia(seleccionada, usuarioActual, comentario);
                cargarIncidencias();
                String mensaje;
                if (accion.equals("Solucionar")) {
                    mensaje = "cerrada";
                } else {
                    mensaje = "reabierta";
                }
                new Alert(Alert.AlertType.INFORMATION, "Incidencia " + mensaje + " exitosamente.").showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error al cambiar el estado de la incidencia: " + e.getMessage()).showAndWait();
            }
        }
    }

    @FXML
    private void onDarDeBajaIncidencia() {
        Incidencia seleccionada = tablaIncidencias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona una incidencia para darla de baja.").showAndWait();
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Dar de Baja");
        confirmacion.setHeaderText("Dar de Baja Incidencia #" + seleccionada.getIdIncidencia());
        confirmacion.setContentText("¿Está seguro de que desea dar de baja esta incidencia?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                incidenciaDao.darDeBaja(seleccionada.getIdIncidencia());

                cargarIncidencias();

                Alert exito = new Alert(Alert.AlertType.INFORMATION);
                exito.setTitle("Operación Exitosa");
                exito.setContentText("Incidencia dada de baja correctamente.");
                exito.showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error al dar de baja la incidencia: " + e.getMessage()).showAndWait();
            }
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