package cl.duoc.gamesfactoryfx.dao.clientes;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

import java.util.List;

// Interfaz con metodos
public interface ClienteDao {
    List<Cliente> listarTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    Cliente buscarPorId(int id) throws PersistenciaException;

    Boolean getConectado();
}
