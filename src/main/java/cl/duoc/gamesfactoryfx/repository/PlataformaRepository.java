package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.model.productos.Plataforma;

import java.util.List;

/**
 * Contrato de acceso a datos de Plataformas.
 * El controlador consume SOLO esta interfaz, nunca la implementacion
 * concreta del DAO (ver MySqlPlataformaRepository).
 */
public interface PlataformaRepository {
    List<Plataforma> listarTodos();
    void insertar(Plataforma plataforma);
    void actualizar(Plataforma plataforma);
    void eliminar(int id);
    Plataforma buscarPorId(int id);
    Boolean getConectado();
}
