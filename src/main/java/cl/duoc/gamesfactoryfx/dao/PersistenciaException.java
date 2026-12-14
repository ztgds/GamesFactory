package cl.duoc.gamesfactoryfx.dao;

import java.sql.SQLException;

/**
 * Error de almacenamiento. Su mensaje se muestra en el área de mensajes de la ventana.
 */
public class PersistenciaException extends SQLException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
