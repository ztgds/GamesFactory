package cl.duoc.gamesfactoryfx.dao.compras;

import cl.duoc.gamesfactoryfx.model.compras.Pedido;

import java.util.List;

// Lo que se puede hacer con los pedidos en la base de datos
public interface PedidoDao {
    List<Pedido> listarTodos();
    void insertar(Pedido pedido);
    void actualizar(Pedido pedido);
    void eliminar(int id);
    Pedido buscarPorId(int id);

    Boolean getConectado();
}
