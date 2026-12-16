package cl.duoc.gamesfactoryfx.repository; // paquete de los repositorios

import cl.duoc.gamesfactoryfx.model.productos.Producto; // el modelo de producto

import java.util.List; // para devolver listas

// El contrato de la capa de datos de productos: solo dice que se puede hacer, no como
public interface ProductoRepository {
    List<Producto> listarTodos(); // sacar todos los productos
    void insertar(Producto producto); // guardar uno nuevo
    void actualizar(Producto producto); // editar uno que ya existe
    void eliminar(int id); // borrarlo por su id
    Producto buscarPorId(int id); // sacarlo por su id
    List<Producto> buscarPorSku(String sku); // sacar los que comparten sku
    void actualizarEstados(); // refrescar el estado de todos los productos
    Boolean getConectado(); // si la base esta respondiendo
}
