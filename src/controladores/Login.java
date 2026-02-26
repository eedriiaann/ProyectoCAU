package controladores;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import modelos.Usuario;
import servicios.UsuarioServicio;
import vistas.VistasControlador;


public class Login {

    private final UsuarioServicio servicio = new UsuarioServicio();
    
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblMensaje;
    @FXML
    private Button btnLogin;


    @FXML
    private void onLoginClicked(ActionEvent event) {
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText();
        if (email.isEmpty() || password.isEmpty()) {
            lblMensaje.setText("Por favor, introduce email y contraseña.");
            return;
        }

        try {
            Usuario usuario = servicio.autenticar(email, password);
            if (usuario == null) {
                lblMensaje.setText("Email o contraseña incorrectos.");
                return;
            }

            switch (usuario.getPerfil()) {
                case ADMINISTRADOR:
                    VistasControlador.mostrarVistaAdministrador(usuario);
                    break;
                case TECNICO:
                    VistasControlador.mostrarVistaTecnico(usuario);
                    break;
                case USUARIO:
                    VistasControlador.mostrarVistaUsuario(usuario);
                    break;
            }
        } catch (Exception e) {
            lblMensaje.setText("Error al conectar con la base de datos.");
            e.printStackTrace();
        }
    }
}