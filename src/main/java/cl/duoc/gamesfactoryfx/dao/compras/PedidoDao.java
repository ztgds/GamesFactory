package cl.duoc.gamesfactoryfx.dao.compras;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.compras.Pedido;

import java.util.List; // para devolver listas

// Lo que se puede hacer con los pedidos en la base de datos
public interface PedidoDao {
    List<Pedido> listarTodos() throws PersistenciaException; // sacar todos los pedidos
    void insertar(Pedido pedido) throws PersistenciaException; // guardar uno nuevo
    void actualizar(Pedido pedido) throws PersistenciaException; // editar uno que ya existe
    void eliminar(int id) throws PersistenciaException; // borrarlo por su id
    Pedido buscarPorId(int id) throws PersistenciaException; // sacarlo por su id

    Boolean getConectado(); // si la base esta respondiendo
}
