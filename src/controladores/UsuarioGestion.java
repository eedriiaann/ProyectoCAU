package controladores;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import modelos.Usuario;
import servicios.UsuarioServicio;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsuarioGestion {

    private final UsuarioServicio usuarioServicio = new UsuarioServicio();

    @FXML
    private TableView<Usuario> tablaUsuarios;
    @FXML
    private TableColumn<Usuario, Integer> colId;
    @FXML
    private TableColumn<Usuario, String> colNombre;
    @FXML
    private TableColumn<Usuario, String> colEmail;
    @FXML
    private TableColumn<Usuario, Usuario.Perfil> colPerfil;
    @FXML
    private ComboBox<String> cbFiltroPerfil;

    @FXML
    public void initialize() {
        cbFiltroPerfil.getItems().addAll("Todos", "USUARIO", "TECNICO", "ADMINISTRADOR");
        cbFiltroPerfil.getSelectionModel().select("Todos");
        cbFiltroPerfil.setOnAction(event -> cargarUsuarios());

        colId.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPerfil.setCellValueFactory(new PropertyValueFactory<>("perfil"));

        colNombre.setCellValueFactory(data -> {
            Usuario u = data.getValue();
            return new javafx.beans.property.SimpleStringProperty(u.getNombre() + " " + u.getApellidos());
        });

        cargarUsuarios();
    }

    private void cargarUsuarios() {
        String filtro = cbFiltroPerfil.getSelectionModel().getSelectedItem();
        List<Usuario> listaBase;
        try {
            listaBase = usuarioServicio.obtenerTodos(filtro);
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error de base de datos al cargar usuarios: " + e.getMessage()).showAndWait();
            throw new RuntimeException(e);
        }

        if (listaBase != null) {
            ObservableList<Usuario> lista = FXCollections.observableArrayList(listaBase);
            tablaUsuarios.setItems(lista);
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al cargar la lista de usuarios.").showAndWait();
        }
    }


    @FXML
    private void onCrearUsuario() {
        try {
            //He hecho un dialog porque no me apetece hacer otro fxml ademas, no creo que al admin le importe que no tenga css
            Dialog<Usuario> dialog = new Dialog<>();
            dialog.setTitle("Crear Nuevo Usuario");
            dialog.setHeaderText("Introduce los datos del nuevo usuario");

            ButtonType crearButtonType = new ButtonType("Crear", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(crearButtonType, ButtonType.CANCEL);

            TextField tfNombre = new TextField();
            tfNombre.setPromptText("Nombre");

            TextField tfApellidos = new TextField();
            tfApellidos.setPromptText("Apellidos");

            TextField tfEmail = new TextField();
            tfEmail.setPromptText("Email");

            PasswordField pfPassword = new PasswordField();
            pfPassword.setPromptText("Contraseña");

            ComboBox<Usuario.Perfil> cbPerfil = new ComboBox<>();
            cbPerfil.getItems().addAll(Usuario.Perfil.USUARIO, Usuario.Perfil.TECNICO, Usuario.Perfil.ADMINISTRADOR);
            cbPerfil.getSelectionModel().selectFirst();

            //Meto todos los tf y demas elementos en un VBOX dentro del dialog
            dialog.getDialogPane().setContent(new VBox(10, new Label("Nombre:"), tfNombre, new Label("Apellidos:"), tfApellidos, new Label("Email:"), tfEmail, new Label("Contraseña:"), pfPassword, new Label("Perfil:"), cbPerfil));

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == crearButtonType) {
                    //Validacion
                    if (tfNombre.getText().trim().isEmpty() || tfApellidos.getText().trim().isEmpty() || tfEmail.getText().trim().isEmpty() || pfPassword.getText().trim().isEmpty()) {
                        new Alert(Alert.AlertType.WARNING, "Todos los campos son obligatorios.").showAndWait();
                        return null;
                    }
                    Usuario u = new Usuario();
                    u.setNombre(tfNombre.getText().trim());
                    u.setApellidos(tfApellidos.getText().trim());
                    u.setEmail(tfEmail.getText().trim());
                    u.setPassword(pfPassword.getText());
                    u.setPerfil(cbPerfil.getValue());
                    u.setActivo(true);
                    return u;
                }
                return null;
            });

            Optional<Usuario> result = dialog.showAndWait();
            result.ifPresent(usuarioNuevo -> {
                try {
                    usuarioServicio.crearUsuario(usuarioNuevo);
                    cargarUsuarios();
                    new Alert(Alert.AlertType.INFORMATION, "Usuario creado correctamente.").showAndWait();
                } catch (SQLException e) {
                    new Alert(Alert.AlertType.ERROR, "Error al crear el usuario: " + e.getMessage()).showAndWait();
                    e.printStackTrace();
                }
            });

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onModificarUsuario() {
        //Selecionar que usuario quiere modificar el admin
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Selecciona un usuario para modificar.").showAndWait();
            return;
        }

        try {
            Dialog<Usuario> dialog = new Dialog<>();
            dialog.setTitle("Modificar Usuario");
            dialog.setHeaderText("Actualiza los datos del usuario");

            ButtonType modificarButtonType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(modificarButtonType, ButtonType.CANCEL);

            TextField tfNombre = new TextField(seleccionado.getNombre());
            TextField tfApellidos = new TextField(seleccionado.getApellidos());
            TextField tfEmail = new TextField(seleccionado.getEmail());
            PasswordField pfPassword = new PasswordField();
            pfPassword.setPromptText("Nueva contraseña (opcional)");

            ComboBox<Usuario.Perfil> cbPerfil = new ComboBox<>();
            cbPerfil.getItems().addAll(Usuario.Perfil.USUARIO, Usuario.Perfil.TECNICO, Usuario.Perfil.ADMINISTRADOR);
            cbPerfil.getSelectionModel().select(seleccionado.getPerfil());

            //Meto todos los tf y demas elementos en un VBOX dentro del dialog
            dialog.getDialogPane().setContent(new VBox(10, new Label("Nombre:"), tfNombre, new Label("Apellidos:"), tfApellidos, new Label("Email:"), tfEmail, new Label("Contraseña (dejar vacía para no cambiar):"), pfPassword, new Label("Perfil:"), cbPerfil));

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == modificarButtonType) {
                    if (tfNombre.getText().trim().isEmpty() || tfApellidos.getText().trim().isEmpty() || tfEmail.getText().trim().isEmpty()) {
                        new Alert(Alert.AlertType.WARNING, "Todos los campos son obligatorios.").showAndWait();
                        return null;
                    }
                    seleccionado.setNombre(tfNombre.getText().trim());
                    seleccionado.setApellidos(tfApellidos.getText().trim());
                    seleccionado.setEmail(tfEmail.getText().trim());
                    if (!pfPassword.getText().isEmpty()) {
                        seleccionado.setPassword(pfPassword.getText());
                    }
                    seleccionado.setPerfil(cbPerfil.getValue());
                    return seleccionado;
                }
                return null;
            });

            Optional<Usuario> result = dialog.showAndWait();
            result.ifPresent(usuarioModificado -> {
                try {
                    usuarioServicio.modificarUsuario(usuarioModificado); // Este método debe actualizar la BD
                    cargarUsuarios();
                    new Alert(Alert.AlertType.INFORMATION, "Usuario modificado correctamente.").showAndWait();
                } catch (SQLException e) {
                    new Alert(Alert.AlertType.ERROR, "Error al modificar el usuario: " + e.getMessage()).showAndWait();
                    e.printStackTrace();
                }
            });

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Error inesperado: " + e.getMessage()).showAndWait();
            e.printStackTrace();
        }
    }

    @FXML
    private void onEliminarUsuario() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Seguro que quieres desactivar el usuario: " + seleccionado.getEmail() + "?");
            Optional<ButtonType> result = confirmacion.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    usuarioServicio.borrarUsuario(seleccionado.getIdUsuario());
                    cargarUsuarios();
                    new Alert(Alert.AlertType.INFORMATION, "Usuario eliminado correctamente.").showAndWait();
                } catch (SQLException e) {
                    new Alert(Alert.AlertType.ERROR, "Error al eliminar el usuario: " + e.getMessage()).showAndWait();
                    throw new RuntimeException(e);
                }
            }
        } else {
            new Alert(Alert.AlertType.WARNING, "Selecciona un usuario para eliminar.").showAndWait();
        }
    }
}