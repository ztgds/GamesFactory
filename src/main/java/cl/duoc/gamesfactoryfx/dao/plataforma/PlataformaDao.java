package cl.duoc.gamesfactoryfx.dao.plataforma;

import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.productos.Plataforma;
import java.util.List;

// Lo que se puede hacer con las plataformas en la base de datos
public interface PlataformaDao {
    List<Plataforma> listarTodos() throws PersistenciaException; // sacar todas las plataformas
    void insertar(Plataforma producto) throws PersistenciaException; // guardar una nueva
    void actualizar(Plataforma producto) throws PersistenciaException; // editar el nombre de una que ya existe
    void eliminar(int id) throws PersistenciaException; // borrarla por su id
    Plataforma buscarPorId(int id) throws PersistenciaException; // sacarla por su id

    Boolean getConectado(); // si la base esta respondiendo
}
