package cl.duoc.gamesfactoryfx.dao.compras;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.compras.Pedido;

import java.util.List;

// Lo que se puede hacer con los pedidos en la base de datos
public interface PedidoDao {
    List<Pedido> listarTodos() throws PersistenciaException;
    void insertar(Pedido pedido) throws PersistenciaException;
    void actualizar(Pedido pedido) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    Pedido buscarPorId(int id) throws PersistenciaException;

    Boolean getConectado();
}
