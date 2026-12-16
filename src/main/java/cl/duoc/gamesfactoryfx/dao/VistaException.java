package cl.duoc.gamesfactoryfx.dao; // paquete de los DAO

import java.io.IOException; // hereda del error de lectura

// Error de la vista: cuando no se puede cargar un FXML o mostrar una pantalla
public class VistaException extends IOException {

    public VistaException(String mensaje) { // recibe el texto que se mostrara
        super(mensaje);
    }
}
