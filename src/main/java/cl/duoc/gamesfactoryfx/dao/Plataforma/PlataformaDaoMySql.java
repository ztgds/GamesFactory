package cl.duoc.gamesfactoryfx.dao.plataforma;

import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.model.productos.Plataforma;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class PlataformaDaoMySql implements PlataformaDao {
    private Boolean conectado;
    public Boolean getConectado() {
        try (Connection con = DatabaseConnection.getConnection();) {
            return true;
        }
        catch (SQLException e) { }

        return false;
    }

    @Override
    public List<Plataforma> listarTodos() {
        List<Plataforma> plataformas = new ArrayList<>();
        final String SQL = "SELECT id, nombre FROM plataforma";

        // Fila por fila, armar cada plataforma
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                plataformas.add(new Plataforma(
                        rs.getInt("id"),
                        rs.getString("nombre")
                ));
            }

            return plataformas;
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Busca una plataforma por su id
    @Override
    public Plataforma buscarPorId(int id) {
        final String SQL = "SELECT id, nombre FROM plataforma WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                conectado = true;

                if (rs.next()) {
                    return new Plataforma(
                            rs.getInt("id"),
                            rs.getString("nombre")
                    );
                }
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


    @Override
    public void insertar(Plataforma plataforma) {
        final String SQL = "INSERT INTO plataforma(nombre) VALUES (?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            // El id se arma solo (auto-incremento), solo se guarda el nombre
            ps.setString(1, plataforma.getNombre());
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Cambiar el nombre de una plataforma que ya existe
    @Override
    public void actualizar(Plataforma plataforma) {
        String sql = "UPDATE plataforma SET nombre = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, plataforma.getNombre());
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Borrar una plataforma por su id
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM plataforma WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
