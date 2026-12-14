package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.util.List;

/**
 * Contrato de acceso a datos de Productos.
 * El controlador consume SOLO esta interfaz, nunca la implementacion
 * concreta del DAO (ver MySqlProductoRepository).
 */
public interface ProductoRepository {
    List<Producto> listarTodos();
    void insertar(Producto producto);
    void actualizar(Producto producto);
    void eliminar(int id);
    Producto buscarPorId(int id);
    List<Producto> buscarPorSku(String sku);
    void actualizarEstados();
    Boolean getConectado();
}
