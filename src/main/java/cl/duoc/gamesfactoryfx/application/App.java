package cl.duoc.gamesfactoryfx.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;


public class App extends Application {
    // Donde se guarda la vista principal (el archivo FXML)
    private static final String VISTA_PRINCIPAL = "/cl/duoc/gamesfactoryfx/view/dashView.fxml";


    @Override
    public void start(Stage stage) throws Exception {
        // Busca el FXML
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }

        // Carga la vista
        Parent root = FXMLLoader.load(vista);

        // Nombre de la ventana, la muestra en pantalla
        stage.setTitle("Administrador de FactoryGames v1.0");
        stage.setScene(new Scene(root, 1280, 720));
        stage.show();
    }
}
