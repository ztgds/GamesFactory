package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.model.compras.Pedido;

import java.util.List;

/**
 * Contrato de acceso a datos de Pedidos.
 * El controlador consume SOLO esta interfaz, nunca la implementacion
 * concreta del DAO (ver MySqlPedidoRepository).
 */
public interface PedidoRepository {
    List<Pedido> listarTodos();
    void insertar(Pedido pedido);
    void actualizar(Pedido pedido);
    void eliminar(int id);
    Pedido buscarPorId(int id);
    Boolean getConectado();
}
