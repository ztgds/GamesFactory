package cl.duoc.gamesfactoryfx.dao.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDaoMySql implements ProductoDao
{
    final String consulta = """
        SELECT p.id, p.id_tipo, p.nombre, p.sku, p.stock, p.estado,
               p.precio_base, p.usado, p.edicion_especial,
               plataforma.id AS plataforma_id, plataforma.nombre AS plataforma_nombre
        FROM producto p
        LEFT JOIN juego ON juego.id = p.id
        LEFT JOIN accesorio ON accesorio.id = p.id
        LEFT JOIN plataforma ON plataforma.id = COALESCE(juego.plataforma_id, accesorio.plataforma_id)
        """;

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
    public List<Producto> listarTodos() throws PersistenciaException
    {
        List<Producto> productos = new ArrayList<>();

        final String sql = consulta;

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
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public Producto buscarPorId(int id) throws PersistenciaException
    {
        final String sql = consulta + " WHERE p.id = ?";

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
            throw new PersistenciaException(e.getMessage());
        }

        return null;
    }

    @Override
    public List<Producto> buscarPorSku(String sku) throws PersistenciaException
    {
        final String sql = consulta + " WHERE p.sku = ?";
        List<Producto> productos = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, sku);

            try (ResultSet rs = ps.executeQuery())
            {
                conectado = true;

                if (rs.next())
                {
                    productos.add(mapProducto(rs));
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return !productos.isEmpty() ? productos : null;
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException
    {
        String sql = (""
                + "INSERT INTO producto (id_tipo, nombre, sku, precio_base, stock, estado, usado, edicion_especial) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        );

        try (Connection con = DatabaseConnection.getConnection();)
        {
            final Integer idGenerado;

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setInt(1, producto.getIdTipo());
                ps.setString(2, producto.getNombre());
                ps.setString(3, producto.getSku());
                ps.setInt(4, producto.getPrecioBase());
                ps.setInt(5, producto.getStock());
                ps.setString(6, producto.getEstado());
                ps.setBoolean(7, producto.getUsado());
                ps.setBoolean(8, producto.getEdicionEspecial());
                // Se verifica que la insercion realmente afecto una fila
                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas < 1) {
                    System.out.println("Advertencia: el insert del Producto no afecto ninguna fila.");
                }

                try (ResultSet key = ps.getGeneratedKeys())
                {
                    if (!key.next())
                    {
                        throw new SQLException("No se pudo obtener el ID generado.");
                    }
                    idGenerado = key.getInt(1);
                }
            }

            // Juego
            if (producto instanceof Juego juego)
            {
                String sqlJuego = "INSERT INTO juego (id, plataforma_id) VALUES (?, ?)";
                try (PreparedStatement psJuego = con.prepareStatement(sqlJuego))
                {
                    psJuego.setInt(1, idGenerado);
                    psJuego.setInt(2, juego.getPlataforma().getId());
                    if (psJuego.executeUpdate() < 1) {
                        System.out.println("Advertencia: no se inserto la fila hijo de juego.");
                    }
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
                    if (psAccesorio.executeUpdate() < 1) {
                        System.out.println("Advertencia: no se inserto la fila hijo de accesorio.");
                    }
                }
            }
            // Consola
            else if (producto instanceof Consola)
            {
                String sqlConsola = "INSERT INTO consola (id) VALUES (?)";
                try (PreparedStatement psConsola = con.prepareStatement(sqlConsola))
                {
                    psConsola.setInt(1, idGenerado);
                    if (psConsola.executeUpdate() < 1) {
                        System.out.println("Advertencia: no se inserto la fila hijo de consola.");
                    }
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException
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
                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas < 1) {
                    System.out.println("Advertencia: el update del Producto " + producto.getId() + " no afecto ninguna fila.");
                }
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
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException
    {
        String sql = "DELETE FROM producto WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: no se encontro el Producto " + id + " para eliminarlo.");
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizarEstados()
    {
        final String sql = """
            UPDATE producto p
            LEFT JOIN detalle_pedido d ON d.producto_id = p.id
            LEFT JOIN (
                SELECT p2.sku FROM producto p2
                LEFT JOIN detalle_pedido d2 ON d2.producto_id = p2.id
                GROUP BY p2.sku
                HAVING COUNT(*) = COUNT(d2.id)
            ) agotados ON agotados.sku = p.sku
            SET p.estado = CASE
                WHEN d.id IS NULL THEN 'Disponible'
                WHEN agotados.sku IS NULL THEN 'No disponible'
                ELSE 'Agotado'
            END
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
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
        sku = sku.substring(sku.indexOf('-') + 1);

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

        producto.setEstado(rs.getString("estado"));

        return producto;
    }
}
