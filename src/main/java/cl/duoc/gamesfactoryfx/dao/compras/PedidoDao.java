package cl.duoc.gamesfactoryfx.dao.compras;

import cl.duoc.gamesfactoryfx.model.compras.Pedido;

import java.util.List;

public interface PedidoDao {
    List<Pedido> listarTodos();
    void insertar(Pedido pedido);
    void actualizar(Pedido pedido);
    void eliminar(int id);
    Pedido buscarPorId(int id);

    Boolean getConectado();
}
