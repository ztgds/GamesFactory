package cl.duoc.gamesfactoryfx.dao.plataforma;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.productos.Plataforma;

import java.util.List;

public interface PlataformaDao {
    List<Plataforma> listarTodos() throws PersistenciaException;
    void insertar(Plataforma producto) throws PersistenciaException;
    void actualizar(Plataforma producto) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
    Plataforma buscarPorId(int id) throws PersistenciaException;

    Boolean getConectado();
}
