package cl.duoc.gamesfactoryfx.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;


// La aplicacion inicia JavaFX y muestra la primera pantalla
public class App extends Application {
    // Donde se guarda la vista principal (el archivo FXML)
    private static final String VISTA_PRINCIPAL = "/cl/duoc/gamesfactoryfx/view/dashView.fxml";


    @Override
    public void start(Stage stage) throws Exception { // JavaFX llama aqui cuando inicia
        // Busca el FXML
        URL vista = App.class.getResource(VISTA_PRINCIPAL); // saca la ruta de los recursos
        if (vista == null) { // si no esta, no puede arrancar
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }

        // Carga la vista
        Parent root = FXMLLoader.load(vista); // lee el FXML y arma la escena

        // Nombre de la ventana, la muestra en pantalla
        stage.setTitle("Administrador de GamesFactory v1.0"); // el titulo
        stage.setScene(new Scene(root, 1280, 720)); // le pone tamaño
        stage.show(); // la deja visible
    }
}
