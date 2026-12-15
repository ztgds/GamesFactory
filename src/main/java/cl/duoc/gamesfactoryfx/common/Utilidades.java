package cl.duoc.gamesfactoryfx.common;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.util.function.Consumer;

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
     * Restringe un TextField para que solo permita valores numericos Integer positivos usando regex.
     */
    public static void restringirFieldIntegerPos(TextField field)
    {
        field.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("^(0|[1-9]\\d*)?$") ? change : null
        ));
    }

    /**
     * Corre una accion deseada dentro del try, y si falla se le avisara al usuario a
     * traves de colorear el campo de texto de color rojo y mostrar una alerta usando un Label.
     */
    public static void validarCampo(TextField campo, Label label, Consumer<String> accion)
    {
        campo.textProperty().addListener((obs, antiguo, nuevo) -> {
            try {
                accion.accept(nuevo);
                campo.setStyle(null);
                label.setText("");
            }
            catch (Exception e) {
                campo.setStyle("-fx-border-color: red;");
                label.setText(e.getMessage());
            }
        });
    }
}
