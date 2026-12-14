package cl.duoc.gamesfactoryfx.dao.clientes;
import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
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
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        final String SQL = "SELECT id, rut, dv_rut, nombre, correo, telefono, direccion FROM cliente";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // Arma el cliente
                clientes.add(new Cliente(
                        rs.getInt("id"),
                        rs.getInt("rut") + "-" + rs.getString("dv_rut"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getInt("telefono"),
                        rs.getString("direccion")
                ));
            }

            return clientes;
        }
        catch (SQLException e) {
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }

    // Busca un cliente por su id
    @Override
    public Cliente buscarPorId(int id) throws PersistenciaException {
        final String SQL = "SELECT id, rut, dv_rut, nombre, correo, telefono, direccion FROM cliente WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next()) {
                    return new Cliente(
                            rs.getInt("id"),
                            rs.getInt("rut") + "-" + rs.getString("dv_rut"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getInt("telefono"),
                            rs.getString("direccion")
                    );
                }
            }
        }
        catch (SQLException e) {
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }

        return null;
    }

    // Agregar cliente nuevo
    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        final String SQL = "INSERT INTO cliente(rut, dv_rut, nombre, correo, telefono, direccion) VALUES (?, ?, ?, ?, ?, ?)";

        // El id lo inventa la base sola, no se le pasa
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, cliente.getNumRut());
            ps.setString(2, cliente.getDvRut());
            ps.setString(3, cliente.getNombre());
            ps.setString(4, cliente.getCorreo());
            ps.setInt(5, cliente.getTelefono());
            ps.setString(6, cliente.getDireccion());
            // Se verifica que la insercion realmente afecto una fila
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: el insert de Cliente no afecto ninguna fila.");
            }
        }
        catch (SQLException e) {
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }

    // Cambiar los datos de un cliente que ya existe
    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre = ?, correo = ?, telefono = ?, direccion = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setInt(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getId());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: el update del Cliente " + cliente.getId() + " no afecto ninguna fila.");
            }
        }
        catch (SQLException e) {
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }
    // Borrar un cliente
    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: no se encontro el Cliente " + id + " para eliminarlo.");
            }
        }
        catch (SQLException e) {
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }
}
