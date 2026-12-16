package cl.duoc.gamesfactoryfx.repository; // paquete de los repositorios

import cl.duoc.gamesfactoryfx.model.clientes.Cliente; // el modelo de cliente

import java.util.List; // para devolver listas

// El contrato de la capa de datos de clientes: solo dice que se puede hacer, no como
public interface ClienteRepository {
    List<Cliente> listarTodos(); // sacar todos los clientes
    void insertar(Cliente cliente); // guardar uno nuevo
    void actualizar(Cliente cliente); // editar uno que ya existe
    void eliminar(int id); // borrarlo por su id
    Cliente buscarPorId(int id); // sacarlo por su id
    Boolean getConectado(); // si la base esta respondiendo
}
