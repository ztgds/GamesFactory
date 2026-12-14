package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDao;
import cl.duoc.gamesfactoryfx.model.productos.Producto;
import javafx.scene.control.Alert;

import java.util.List;

/**
 * Repository de Productos: expone al controlador solo el contrato
 * ProductoRepository y delega cada operacion al DAO inyectado (referencia
 * a la interfaz, no a la clase concreta).
 */
public class MySqlProductoRepository implements ProductoRepository {
    private final ProductoDao dao;

    public MySqlProductoRepository(ProductoDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Producto> listarTodos() {
        try {
            return dao.listarTodos();
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null;
    }

    @Override
    public void insertar(Producto producto) {
        try {
            dao.insertar(producto);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Producto producto) {
        try {
            dao.actualizar(producto);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) {
        try {
            dao.eliminar(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Producto buscarPorId(int id) {
        try {
           return dao.buscarPorId(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null;
    }

    @Override
    public List<Producto> buscarPorSku(String sku) {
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
    public void actualizarEstados() {
        try {
            dao.actualizarEstados();
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Boolean getConectado() {
        return dao.getConectado();
    }
}
