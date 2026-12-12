package cl.duoc.gamesfactoryfx.dao.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDaoMySql implements ProductoDao
{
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
    public List<Producto> listarTodos()
    {
        List<Producto> productos = new ArrayList<>();

        final String sql = "SELECT id, id_tipo, nombre, sku, stock, estado, precio_base, usado, edicion_especial FROM producto";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                productos.add(mapProducto(rs));
            }

            return productos;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Producto buscarPorId(int id)
    {
        final String sql = "SELECT id, id_tipo, nombre, sku, stock, estado, precio_base, usado, edicion_especial FROM producto FROM cliente WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                conectado = true;

                if (rs.next())
                {
                    return mapProducto(rs);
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
    public void insertar(Producto producto)
    {
        String sql = (""
                + "INSERT INTO producto (id_tipo, plataforma_id, nombre, sku, precio_base, stock, estado, usado, edicion_especial) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        );

        try (Connection con = DatabaseConnection.getConnection();)
        {
            final Integer idGenerado;

            try (PreparedStatement ps = con.prepareStatement(sql);)
            {
                ps.setInt(1, producto.getIdTipo());
                //ps.setInt(1, producto.getPlataforma().getId());
                ps.setString(2, producto.getNombre());
                ps.setString(3, producto.getSku());
                ps.setInt(4, producto.getPrecioBase());
                ps.setInt(5, producto.getStock());
                ps.setString(6, producto.getEstado());
                ps.setBoolean(7, producto.getUsado());
                ps.setBoolean(8, producto.getEdicionEspecial());
                ps.executeUpdate();

                try (ResultSet key = ps.getGeneratedKeys())
                {
                    idGenerado = key.getInt(1);
                }
            }

            if (idGenerado == null)
            {
                throw new SQLException("No se pudo obtener el ID generado.");
            }

            // Juego
            if (producto instanceof Juego juego)
            {
                String sqlJuego = "INSERT INTO juego (id, plataforma_id) VALUES (?, ?)";
                try (PreparedStatement psJuego = con.prepareStatement(sqlJuego))
                {
                    psJuego.setInt(1, idGenerado);
                    psJuego.setInt(2, juego.getPlataforma().getId());
                    psJuego.executeUpdate();
                }
            }
            // Accesorio
            else if (producto instanceof Accesorio accesorio)
            {
                String sqlAcc = "INSERT INTO accesorio (id, plataforma_id) VALUES (?, ?)";
                try (PreparedStatement psAccesorio = con.prepareStatement(sqlAcc))
                {
                    psAccesorio.setInt(1, idGenerado);
                    psAccesorio.setInt(2, accesorio.getPlataforma().getId());
                    psAccesorio.executeUpdate();
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizar(Producto producto)
    {
        String sql = (""
                + "UPDATE producto "
                + "SET id_tipo = ?, nombre = ?, sku = ?, precio_base = ?, stock = ?, estado = ?, usado = ?, edicion_especial = ? "
                + "WHERE id = ?"
        );

        try (Connection con = DatabaseConnection.getConnection())
        {
            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, producto.getIdTipo());
                ps.setString(2, producto.getNombre());
                ps.setString(3, producto.getSku());
                ps.setInt(4, producto.getPrecioBase());
                ps.setInt(5, producto.getStock());
                ps.setString(6, producto.getEstado());
                ps.setBoolean(7, producto.getUsado());
                ps.setBoolean(8, producto.getEdicionEspecial());
                ps.setInt(9, producto.getId());
                ps.executeUpdate();
            }

            // Producto de tipo Juego
            if (producto instanceof Juego juego)
            {
                String sqlJuego = "UPDATE juego SET plataforma_id = ? WHERE id = ?";
                try (PreparedStatement psJuego = con.prepareStatement(sqlJuego))
                {
                    psJuego.setInt(1, juego.getPlataforma().getId());
                    psJuego.setInt(2, juego.getId());
                    psJuego.executeUpdate();
                }
            }
            else if (producto instanceof Accesorio accesorio)
            {
                String sqlAcc = "UPDATE accesorio SET plataforma_id = ? WHERE id = ?";
                try (PreparedStatement psAccesorio = con.prepareStatement(sqlAcc))
                {
                    psAccesorio.setInt(1, accesorio.getPlataforma().getId());
                    psAccesorio.setInt(2, accesorio.getId());
                    psAccesorio.executeUpdate();
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(int id)
    {
        String sql = "DELETE FROM producto WHERE id = ?";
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

    /**
     * Crea y retorna un producto en base al resultado de los datos dentro de la base de datos.
     */
    private Producto mapProducto(ResultSet rs) throws SQLException
    {
        Integer id = rs.getInt("id");
        Integer idTipo = rs.getInt("id_tipo");
        String nombre = rs.getString("nombre");
        String sku = rs.getString("sku");
        Integer precioBase = rs.getInt("precio_base");
        Integer stock = rs.getInt("stock");
        Boolean usado = rs.getBoolean("usado");
        Boolean edicionEspecial = rs.getBoolean("edicion_especial");

        Producto producto;
        Plataforma plataforma;

        producto = switch (idTipo) {
            case ProductoConstants.ID_TIPO_CONSOLA -> new Consola(
                    id, nombre, sku, precioBase, stock, usado, edicionEspecial
            );
            case ProductoConstants.ID_TIPO_JUEGO -> {
                plataforma = new Plataforma(rs.getInt("plataforma_id"), rs.getString("plataforma_nombre"));

                yield new Juego(
                        id, nombre, sku, precioBase, stock, usado, edicionEspecial, plataforma
                );
            }
            case ProductoConstants.ID_TIPO_ACCESORIO -> {
                plataforma = new Plataforma(rs.getInt("plataforma_id"), rs.getString("plataforma_nombre"));

                yield new Accesorio(
                        id, nombre, sku, precioBase, stock, usado, edicionEspecial, plataforma
                );
            }
            default -> throw new SQLException("Tipo de producto desconocido: " + idTipo);
        };

        return producto;
    }
}
