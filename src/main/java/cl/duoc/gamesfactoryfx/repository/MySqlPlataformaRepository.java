package cl.duoc.gamesfactoryfx.repository; // paquete de los repositorios

import cl.duoc.gamesfactoryfx.common.Utilidades; // las alertas de pantalla
import cl.duoc.gamesfactoryfx.dao.PersistenciaException; // el error de la capa de datos
import cl.duoc.gamesfactoryfx.dao.plataforma.PlataformaDao; // el contrato de operaciones con plataformas
import cl.duoc.gamesfactoryfx.model.productos.Plataforma; // el modelo de plataforma
import javafx.scene.control.Alert; // el tipo de alerta de JavaFX

import java.util.List; // para devolver listas

// le pasa al controlador solo la interfaz al DAO
public class MySqlPlataformaRepository implements PlataformaRepository {
    private final PlataformaDao dao; // el DAO concreto que recibe por el constructor

    // el controlador decide que DAO usa (MySql, otro, prueba)
    public MySqlPlataformaRepository(PlataformaDao dao) {
        this.dao = dao;
    }

    @Override // marcar que se implementa el metodo de la interfaz
    public List<Plataforma> listarTodos() { // sacar todas las plataformas
        try {
            return dao.listarTodos(); // la consulta la hace el DAO
        }
        catch (PersistenciaException e) { // si la base no responde
            e.printStackTrace(); // dejar rastro en consola
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage()); // avisar en pantalla
        }

        return null; // si fallo no hay lista que devolver
    }

    @Override
    public void insertar(Plataforma c) { // guardar una plataforma nueva
        try {
            dao.insertar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Plataforma c) { // editar el nombre de una plataforma que ya existe
        try {
            dao.actualizar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) { // borrar una plataforma por su id
        try {
            dao.eliminar(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Plataforma buscarPorId(int id) { // sacar una plataforma por su id
        try {
            return dao.buscarPorId(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null; // si fallo no hay plataforma
    }

    @Override
    public Boolean getConectado() { // si la base esta respondiendo
        return dao.getConectado();
    }
}
