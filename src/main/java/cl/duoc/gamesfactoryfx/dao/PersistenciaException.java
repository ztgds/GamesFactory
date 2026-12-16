package cl.duoc.gamesfactoryfx.dao; // paquete de los DAO

import java.sql.SQLException; // hereda del error de base de datos

// Error de almacenamiento: su mensaje se muestra en el area de mensajes de la ventana
public class PersistenciaException extends SQLException {

    public PersistenciaException(String mensaje) { // solo el texto del error
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) { // el texto y el error original que lo provoco
        super(mensaje, causa);
    }
}
