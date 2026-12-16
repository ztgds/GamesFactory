package cl.duoc.gamesfactoryfx.dao.clientes;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

import java.util.List; // para devolver listas

// Interfaz con metodos
public interface ClienteDao {
    List<Cliente> listarTodos() throws PersistenciaException; // sacar todos los clientes
    void insertar(Cliente cliente) throws PersistenciaException; // guardar uno nuevo
    void actualizar(Cliente cliente) throws PersistenciaException; // editar uno que ya existe
    void eliminar(int id) throws PersistenciaException; // borrarlo por su id
    Cliente buscarPorId(int id) throws PersistenciaException; // sacarlo por su id

    Boolean getConectado(); // si la base esta respondiendo
}
