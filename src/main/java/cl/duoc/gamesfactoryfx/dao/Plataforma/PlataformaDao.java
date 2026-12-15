package cl.duoc.gamesfactoryfx.dao.Plataforma;

import cl.duoc.gamesfactoryfx.model.productos.Plataforma;

import java.util.List;

public interface PlataformaDao {
    List<Plataforma> listarTodos();
    void insertar(Plataforma producto);
    void actualizar(Plataforma producto);
    void eliminar(int id);
    Plataforma buscarPorId(int id);

    Boolean getConectado();
}
