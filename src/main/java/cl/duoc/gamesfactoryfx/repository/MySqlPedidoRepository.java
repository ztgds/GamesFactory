package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.dao.compras.PedidoDao;
import cl.duoc.gamesfactoryfx.model.compras.Pedido;
import javafx.scene.control.Alert;

import java.util.List;

/**
 * Repository de Pedidos: expone al controlador solo el contrato
 * PedidoRepository y delega cada operacion al DAO inyectado.
 */
public class MySqlPedidoRepository implements PedidoRepository {
    private final PedidoDao dao;

    public MySqlPedidoRepository(PedidoDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Pedido> listarTodos() {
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
    public void insertar(Pedido c) {
        try {
            dao.insertar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Pedido c) {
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
    public Pedido buscarPorId(int id) {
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
