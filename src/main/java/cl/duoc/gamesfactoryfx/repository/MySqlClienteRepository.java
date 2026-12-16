package cl.duoc.gamesfactoryfx.repository; // paquete de los repositorios

import cl.duoc.gamesfactoryfx.common.Utilidades; // las alertas de pantalla
import cl.duoc.gamesfactoryfx.dao.PersistenciaException; // el error de la capa de datos
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDao; // el contrato de operaciones con clientes
import cl.duoc.gamesfactoryfx.model.clientes.Cliente; // el modelo de cliente
import javafx.scene.control.Alert; // el tipo de alerta de JavaFX

import java.util.List; // para devolver listas

// le pasa al controlador solo la interfaz al DAO
public class MySqlClienteRepository implements ClienteRepository {
    private final ClienteDao dao; // el DAO concreto que recibe por el constructor

    // el controlador decide que DAO usa (MySql, otro, prueba)
    public MySqlClienteRepository(ClienteDao dao) {
        this.dao = dao;
    }

    @Override // marcar que se implementa el metodo de la interfaz
    public List<Cliente> listarTodos() { // sacar todos los clientes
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
    public void insertar(Cliente c) { // guardar un cliente nuevo
        try {
            dao.insertar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Cliente c) { // editar un cliente que ya existe
        try {
            dao.actualizar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) { // borrar un cliente por su id
        try {
            dao.eliminar(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Cliente buscarPorId(int id) { // sacar un cliente por su id
        try {
            return dao.buscarPorId(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null; // si falla no hay cliente
    }

    @Override
    public Boolean getConectado() { // si la base esta respondiendo
        return dao.getConectado();
    }
}
