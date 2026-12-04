package cl.duoc.gamesfactoryfx.dao.clientes;
import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDaoMySql implements ClienteDao
{
    /**
     * Se asume que esta conectado con exito para correr el primer codigo.
     */
    private Boolean conectado;
    public Boolean getConectado() {
        try (Connection con = DatabaseConnection.getConnection();)
        {
            return true;
        }

        catch (SQLException e) { }

        return false;
    }

    @Override
    public List<Cliente> listarTodos()
    {
        List<Cliente> clientes = new ArrayList<>();
        final String sql = "SELECT id, rut, nombre, correo, ciudad FROM cliente";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next()) {
                clientes.add(new Cliente(
                    rs.getInt("id"),
                    "0000000-0",
                    rs.getString("nombre"),
                    rs.getString("correo"),
                    rs.getString("direccion")
                ));
            }

            return clientes;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Cliente buscarPorId(int id)
    {
        final String sql = "SELECT id, rut, nombre, correo, ciudad FROM cliente WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                conectado = true;

                if (rs.next())
                {
                    return new Cliente(
                            rs.getInt("id"),
                            "0000000-0",
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("direccion")
                    );
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public void insertar(Cliente cliente)
    {
        final String sql = "INSERT INTO cliente(rut, nombre, correo, ciudad) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, "0000000-0");
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getDireccion());
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizar(Cliente cliente)
    {
        String sql = "UPDATE cliente SET nombre = ?, correo = ?, ciudad = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getDireccion());
            ps.setInt(4, cliente.getId());
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }
    @Override
    public void eliminar(int id)
    {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }
}