package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.model.productos.Plataforma;
import java.util.List;

// El contrato de la capa de datos de plataformas: solo dice que se puede hacer, no como
public interface PlataformaRepository {
    List<Plataforma> listarTodos(); // sacar todas las plataformas
    void insertar(Plataforma plataforma); // guardar una nueva
    void actualizar(Plataforma plataforma); // editar el nombre de una que ya existe
    void eliminar(int id); // borrarla por su id
    Plataforma buscarPorId(int id); // sacarla por su id
    Boolean getConectado(); // si la base esta respondiendo
}
