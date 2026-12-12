package cl.duoc.gamesfactoryfx.dao.clientes;
import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ClienteDaoMySql implements ClienteDao {
    private Boolean conectado;
    // Prueba si la base esta respondiendo
    public Boolean getConectado() {
        try (Connection con = DatabaseConnection.getConnection();) {
            return true;
        }

        catch (SQLException e) { }

        return false;
    }

    // Saca la lista completa de clientes
    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();
        final String SQL = "SELECT id, rut, nombre, correo, ciudad FROM cliente";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // Arma el cliente
                clientes.add(new Cliente(
                    rs.getInt("id"),
                    "0000000-0",
                    rs.getString("nombre"),
                    rs.getString("correo"),
                    0,
                    rs.getString("direccion")
                ));
            }

            return clientes;
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Busca un cliente por su id
    @Override
    public Cliente buscarPorId(int id) {
        final String SQL = "SELECT id, rut, nombre, correo, direccion FROM cliente WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                conectado = true;

                // Si hay fila, la devuelve, si no, no existe
                if (rs.next()) {
                    return new Cliente(
                            rs.getInt("id"),
                            "0000000-0",
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            0,
                            rs.getString("direccion")
                    );
                }
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Agregar cliente nuevo
    @Override
    public void insertar(Cliente cliente) {
        final String SQL = "INSERT INTO cliente(rut, nombre, correo, direccion) VALUES (?, ?, ?, ?)";

        // El id lo inventa la base sola, no se le pasa
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, "0000000-0");
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getDireccion());
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Cambiar los datos de un cliente que ya existe
    @Override
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, correo = ?, direccion = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getDireccion());
            ps.setInt(4, cliente.getId());
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Borrar un cliente
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM cliente WHERE id = ?";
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
