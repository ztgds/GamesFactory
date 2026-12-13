package cl.duoc.gamesfactoryfx.dao.productos;

import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.util.List;


public interface ProductoDao {
    List<Producto> listarTodos();
    void insertar(Producto producto);
    void actualizar(Producto producto);
    void eliminar(int id);
    Producto buscarPorId(int id);
    List<Producto> buscarPorSku(String sku);
    Boolean getConectado();
    void actualizarEstados();
}
