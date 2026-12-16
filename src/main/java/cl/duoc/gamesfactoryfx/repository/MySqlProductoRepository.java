package cl.duoc.gamesfactoryfx.repository; // paquete de los repositorios

import cl.duoc.gamesfactoryfx.common.Utilidades; // las alertas de pantalla
import cl.duoc.gamesfactoryfx.dao.PersistenciaException; // el error de la capa de datos
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDao; // el contrato de operaciones con productos
import cl.duoc.gamesfactoryfx.model.productos.Producto; // el modelo de producto
import javafx.scene.control.Alert; // el tipo de alerta de JavaFX

import java.util.List; // para devolver listas

// le pasa al controlador solo la interfaz al DAO
public class MySqlProductoRepository implements ProductoRepository {
    private final ProductoDao dao; // el DAO concreto que recibe por el constructor

    // Inyeccion: el controlador decide que DAO usa (MySql, otro, prueba...)
    public MySqlProductoRepository(ProductoDao dao) {
        this.dao = dao;
    }

    @Override // marcar que se implementa el metodo de la interfaz
    public List<Producto> listarTodos() { // sacar todos los productos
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
    public void insertar(Producto producto) { // guardar un producto nuevo
        try {
            dao.insertar(producto);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Producto producto) { // editar un producto que ya existe
        try {
            dao.actualizar(producto);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) { // borrar por su id
        try {
            dao.eliminar(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Producto buscarPorId(int id) { // sacar un producto por su id
        try {
           return dao.buscarPorId(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null; // si fallo no hay producto
    }

    @Override
    public List<Producto> buscarPorSku(String sku) { // sacar los que comparten el mismo sku
        try {
            return dao.buscarPorSku(sku);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null;
    }

    @Override
    public void actualizarEstados() { // refrescar el estado de todos los productos en la base
        try {
            dao.actualizarEstados();
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Boolean getConectado() { // si la base esta respondiendo
        return dao.getConectado();
    }
}
