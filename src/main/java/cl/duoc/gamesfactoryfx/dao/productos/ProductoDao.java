package cl.duoc.gamesfactoryfx.dao.productos; // paquete de los DAO de productos

import cl.duoc.gamesfactoryfx.dao.PersistenciaException; // el error que se lanza si algo falla
import cl.duoc.gamesfactoryfx.model.productos.Producto; // el modelo de producto

import java.util.List; // para devolver listas


// Lo que se puede hacer con los productos en la base de datos
public interface ProductoDao {
    List<Producto> listarTodos() throws PersistenciaException; // sacar todos los productos
    void insertar(Producto producto) throws PersistenciaException; // guardar uno nuevo
    void actualizar(Producto producto) throws PersistenciaException; // editar uno que ya existe
    void eliminar(int id) throws PersistenciaException; // borrarlo por su id
    Producto buscarPorId(int id) throws PersistenciaException; // sacarlo por su id
    List<Producto> buscarPorSku(String sku) throws PersistenciaException; // sacar los que comparten sku
    Boolean getConectado(); // si la base esta respondiendo
    void actualizarEstados() throws PersistenciaException; // refrescar el estado de todos los productos
}
