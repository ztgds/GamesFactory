package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

import java.util.List;

/**
 * Contrato de acceso a datos de Clientes.
 *
 * La capa de presentacion (controladores) consume SOLO esta interfaz,
 * nunca la implementacion concreta del DAO. Asi la logica de negocio
 * queda desacoplada de como se persisten los datos (base de datos,
 * archivo, etc.).
 */
public interface ClienteRepository {
    List<Cliente> listarTodos();
    void insertar(Cliente cliente);
    void actualizar(Cliente cliente);
    void eliminar(int id);
    Cliente buscarPorId(int id);
    Boolean getConectado();
}
