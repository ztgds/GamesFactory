package cl.duoc.gamesfactoryfx.dao;

import java.io.IOException;

/**
 * Si no se logra conectar a la base de datos dentro de los controladores de la GUI..
 */
public class VistaException extends IOException {

    public VistaException(String mensaje) {
        super(mensaje);
    }
}
