package cl.duoc.gamesfactoryfx.common; // paquete de utilidades comunes

import javafx.scene.control.Alert; // los mensajes de la pantalla
import javafx.scene.control.Label; // el texto de error bajo el campo
import javafx.scene.control.TextField; // los campos de texto
import javafx.scene.control.TextFormatter; // para limitar que se puede escribir

import java.util.function.Consumer; // para pasar una accion como parametro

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
        Alert alerta = new Alert(tipo); // arma la alerta del tipo que pidan
        alerta.setTitle(titulo); // el titulo de la ventanita
        alerta.setHeaderText(null); // sin encabezado, solo el mensaje
        alerta.setContentText(mensaje); // el texto que se va a leer
        alerta.showAndWait(); // la muestra y espera que la cierren
    }

    /**
     * Restringe un TextField para que solo permita valores numericos Integer positivos usando regex.
     */
    public static void restringirFieldIntegerPos(TextField field)
    {
        field.setTextFormatter(new TextFormatter<>(change -> // solo deja lo que pasa el filtro
                change.getControlNewText().matches("^(0|[1-9]\\d*)?$") ? change : null // numero entero positivo o vacio
        ));
    }

    /**
     * Corre una accion deseada dentro del try, y si falla se le avisara al usuario a
     * traves de colorear el campo de texto de color rojo y mostrar una alerta usando un Label.
     */
    public static void validarCampo(TextField campo, Label label, Consumer<String> accion)
    {
        campo.textProperty().addListener((obs, antiguo, nuevo) -> { // mira cada cambio del campo
            try {
                accion.accept(nuevo); // prueba el nuevo valor contra la accion
                campo.setStyle(null); //
                label.setText(""); // esconde el mensaje de error
            }
            catch (Exception e) { // si algo no esta bien
                campo.setStyle("-fx-border-color: red;"); // lo marca en rojo
                label.setText(e.getMessage()); // deja el motivo bajo el campo
            }
        });
    }
}
