package cl.duoc.gamesfactoryfx.dao.plataforma;

import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.productos.Plataforma;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// El DAO de plataformas: la logica para hablar con la tabla plataforma en MySQL
public class PlataformaDaoMySql implements PlataformaDao {
    private Boolean conectado; // guarda si la base respondio en la ultima prueba
    public Boolean getConectado() { // saca esa banderita
        try (Connection con = DatabaseConnection.getConnection();) { // abre una conexion nueva
            return true; // si se abrio, esta conectada
        }
        catch (SQLException e) { } // si fallo, se cae al catch

        return false; // no se pudo conectar
    }

    @Override
    public List<Plataforma> listarTodos() throws PersistenciaException { // la lista completa de plataformas
        List<Plataforma> plataformas = new ArrayList<>(); // la lista vacia que se va llenando
        final String SQL = "SELECT id, nombre FROM plataforma"; // la consulta que saca todas

        // Fila por fila, armar cada plataforma
        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(SQL); // prepara la consulta
             ResultSet rs = ps.executeQuery()) { // la ejecuta y queda lista el resultado
            while (rs.next()) { // mientras haya filas que leer
                plataformas.add(new Plataforma(
                        rs.getInt("id"), // el id de la fila
                        rs.getString("nombre") // el nombre de la fila
                ));
            }

            return plataformas; // devuelve la lista ya llena
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace(); // deja rastro en consola
            throw new PersistenciaException(e.getMessage()); // lo pasa al de arriba
        }
    }

    // Busca una plataforma por su id
    @Override
    public Plataforma buscarPorId(int id) throws PersistenciaException {
        final String SQL = "SELECT id, nombre FROM plataforma WHERE id = ?"; // la consulta que busca por id

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(SQL)) { // prepara la consulta
            ps.setInt(1, id); // pone el id en el lugar del ?

            try (ResultSet rs = ps.executeQuery()) { // ejecuta y queda lista el resultado
                conectado = true; // la base respondio

                if (rs.next()) { // si existe una fila
                    return new Plataforma(
                            rs.getInt("id"), // el id
                            rs.getString("nombre") // el nombre
                    );
                }
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return null; // si no hay fila, no hay plataforma
    }


    @Override
    public void insertar(Plataforma plataforma) throws PersistenciaException { // guarda una plataforma nueva
        final String SQL = "INSERT INTO plataforma(nombre) VALUES (?)"; // la consulta de insercion

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(SQL)) { // prepara la consulta
            // El id se arma solo (auto-incremento), solo se guarda el nombre
            ps.setString(1, plataforma.getNombre()); // pone el nombre en el lugar del ?
            ps.executeUpdate(); // lo guarda
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    // Cambiar el nombre de una plataforma que ya existe
    @Override
    public void actualizar(Plataforma plataforma) throws PersistenciaException {
        String sql = "UPDATE plataforma SET nombre = ? WHERE id = ?"; // la consulta de edicion

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setString(1, plataforma.getNombre()); // el nombre nuevo
            ps.executeUpdate(); // lo guarda
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    // Borrar una plataforma por su id
    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM plataforma WHERE id = ?"; // la consulta de borrado
        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, id); // el id a borrar
            ps.executeUpdate(); // lo borra
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }
}
