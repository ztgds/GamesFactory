package cl.duoc.gamesfactoryfx.dao.productos;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.util.List;


public interface ProductoDao {
    List<Producto> listarTodos() throws PersistenciaException;
    void insertar(Producto producto) throws PersistenciaException;
    void actualizar(Producto producto) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    Producto buscarPorId(int id) throws PersistenciaException;
    List<Producto> buscarPorSku(String sku) throws PersistenciaException;
    Boolean getConectado();
    void actualizarEstados() throws PersistenciaException;
}
