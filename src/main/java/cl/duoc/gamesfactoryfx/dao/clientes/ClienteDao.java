package cl.duoc.gamesfactoryfx.dao.clientes;

import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

import java.util.List;

public interface ClienteDao
{
    List<Cliente> listarTodos();
    void insertar(Cliente cliente);
    void actualizar(Cliente cliente);
    void eliminar(int id);
    Cliente buscarPorId(int id);

    Boolean getConectado();
}
