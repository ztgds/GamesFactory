package cl.duoc.gamesfactoryfx.repository;

import cl.duoc.gamesfactoryfx.common.Utilidades;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.dao.plataforma.PlataformaDao;
import cl.duoc.gamesfactoryfx.model.productos.Plataforma;
import javafx.scene.control.Alert;

import java.util.List;

/**
 * Repository de Plataformas: expone al controlador solo el contrato
 * PlataformaRepository y delega cada operacion al DAO inyectado.
 */
public class MySqlPlataformaRepository implements PlataformaRepository {
    private final PlataformaDao dao;

    public MySqlPlataformaRepository(PlataformaDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Plataforma> listarTodos() {
        try {
            return dao.listarTodos();
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null;
    }

    @Override
    public void insertar(Plataforma c) {
        try {
            dao.insertar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void actualizar(Plataforma c) {
        try {
            dao.actualizar(c);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) {
        try {
            dao.eliminar(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    @Override
    public Plataforma buscarPorId(int id) {
        try {
            return dao.buscarPorId(id);
        }
        catch (PersistenciaException e) {
            e.printStackTrace();
            Utilidades.mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }

        return null;
    }

    @Override
    public Boolean getConectado() {
        return dao.getConectado();
    }
}
