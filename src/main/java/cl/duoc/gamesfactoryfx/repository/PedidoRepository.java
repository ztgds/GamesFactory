package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.model.compras.Pedido;
import java.util.List;

// El contrato de la capa de datos de pedidos: solo dice que se puede hacer, no como
public interface PedidoRepository {
    List<Pedido> listarTodos(); // sacar todos los pedidos
    void insertar(Pedido pedido); // guardar uno nuevo
    void actualizar(Pedido pedido); // editar uno que ya existe
    void eliminar(int id); // borrarlo por su id
    Pedido buscarPorId(int id); // sacarlo por su id
    Boolean getConectado(); // si la base esta respondiendo
}
