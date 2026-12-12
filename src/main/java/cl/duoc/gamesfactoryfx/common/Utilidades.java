package cl.duoc.gamesfactoryfx.common;

import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/**
 * Serie de utilidades para la Interfaz de usuario
 */
public class Utilidades
{
    /**
     * Muestra una alerta en pantalla.
     */
    public static void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje)
    {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Restringe un TextField para que solo permita valores numericos Integer positivos.
     */
    public static void restringirFieldIntegerPos(TextField field)
    {
        field.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("^(0|[1-9]\\d*)?$") ? change : null
        ));
    }

}
