package cl.duoc.gamesfactoryfx.application; // paquete de la entrada de la app

import javafx.application.Application;
import javafx.fxml.FXMLLoader; // el que lee los archivos FXML
import javafx.scene.Parent;
import javafx.scene.Scene; // la escena que va dentro de la ventana
import javafx.stage.Stage; // la ventana principal
import java.net.URL; // para referir la vista por su ruta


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
