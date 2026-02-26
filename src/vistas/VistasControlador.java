package vistas;

import controladores.MainViewAdministrador;
import controladores.MainViewTecnico;
import controladores.MainViewUsuario;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import modelos.Usuario;

import java.io.IOException;

public class VistasControlador extends Application {
    private static Stage stage;
    private static final String CSS_PATH = "/resources/css/estilos.css";

    public static void main(String[] args) {
        launch(args);
    }

    public void setStage(Stage s) {
        stage = s;
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        primaryStage.setTitle("Gestor de incidencias chupi guay");
        primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/images/app_icon.png")));
        setStage(primaryStage);
        Parent root = FXMLLoader.load(getClass().getResource("/vistas/login.fxml"));
        Scene scene = new Scene(root);
        //Inyecto el css en la escena
        scene.getStylesheets().add(getClass().getResource(CSS_PATH).toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Este metodo es el que uso para cambiar la escena pasandole el fxml
    public static FXMLLoader mostrar(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(VistasControlador.class.getResource("/vistas/" + fxml));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(VistasControlador.class.getResource(CSS_PATH).toExternalForm());

        stage.setScene(scene);
        stage.show();
        return loader;
    }

    // Método para que en caso de que el perfil de usuario sea tecnico te envie a la view de tecnico
    public static FXMLLoader mostrarVistaTecnico(Usuario usuario) throws IOException {
        FXMLLoader loader = mostrar("mainViewTecnico.fxml");
        MainViewTecnico controller = loader.getController();
        controller.setUsuarioActual(usuario);
        return loader;
    }

    // Método para que en caso de que el perfil de usuario sea admin te envie a la view de admin
    public static FXMLLoader mostrarVistaAdministrador(Usuario usuario) throws IOException {
        FXMLLoader loader = mostrar("mainViewAdministrador.fxml");
        MainViewAdministrador controller = loader.getController();
        controller.setUsuarioActual(usuario);
        return loader;
    }

    // Método para que en caso de que el perfil de usuario sea usuario te envie a la view de usuario
    public static FXMLLoader mostrarVistaUsuario(Usuario usuario) throws IOException {
        FXMLLoader loader = mostrar("mainViewUsuario.fxml");
        MainViewUsuario controller = loader.getController();
        controller.setUsuarioActual(usuario);
        return loader;
    }
}