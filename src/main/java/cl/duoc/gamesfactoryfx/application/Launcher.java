package cl.duoc.gamesfactoryfx.application; // paquete de la entrada de la app

import javafx.application.Application;

// Llama a la clase App para que se ejecute desde un main
public class Launcher {
    public static void main(String[] args) { // el punto de partida que corre la app
        Application.launch(App.class, args); // le pasa la clase App a JavaFX para que inicie
    }
}
