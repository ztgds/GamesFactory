package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.dao.clientes.ClienteDao;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDao;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.Producto;
import javafx.scene.control.Alert;

import java.util.List;

/**
 * Repository de Clientes: centraliza las operaciones sobre la coleccion
 * de clientes y expone solo el contrato ClienteRepository al controlador.
 *
 * Guarda la REFERENCIA A LA INTERFAZ ClienteDao, no a la clase concreta:
 * la implementacion concreta (MySql) se inyecta por el constructor, de
 * modo que la logica de negocio no depende de como se persisten los datos.
 */
public class MySqlClienteRepository implements ClienteRepository {
    private final ClienteDao dao;

    public MySqlClienteRepository(ClienteDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Cliente> listarTodos() {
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
    public void insertar(Cliente c) {
        try {
            dao.insertar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Cliente c) {
        try {
            dao.actualizar(c);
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
    public Cliente buscarPorId(int id) {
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
    public Boolean getConectado() {
        return dao.getConectado();
    }
}