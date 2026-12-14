package cl.duoc.gamesfactoryfx.dao.compras;

import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDao;
import cl.duoc.gamesfactoryfx.dao.productos.ProductoDaoMySql;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.compras.Pedido;
import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDaoMySql implements PedidoDao
{
    private final ProductoDao productoDao = new ProductoDaoMySql();

    private Boolean conectado;

    @Override
    public Boolean getConectado()
    {
        try (Connection con = DatabaseConnection.getConnection())
        {
            conectado = true;
            return true;
        }
        catch (SQLException e)
        {
            conectado = false;
            return false;
        }
    }

    @Override
    public List<Pedido> listarTodos() throws PersistenciaException
    {
        final String sql = """
            SELECT p.id, p.cliente_id, p.fecha_pedido, p.estado, p.total,
                   c.rut, c.dv_rut, c.nombre AS cliente_nombre, c.correo, c.telefono, c.direccion
            FROM pedido p
            INNER JOIN cliente c ON p.cliente_id = c.id
            """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            conectado = true;
            while (rs.next())
            {
                pedidos.add(mapPedido(con, rs));
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return pedidos;
    }

    @Override
    public Pedido buscarPorId(int id) throws PersistenciaException
    {
        final String s = """
            SELECT p.id, p.cliente_id, p.fecha_pedido, p.estado, p.total,
                   c.rut, c.dv_rut, c.nombre AS cliente_nombre, c.correo, c.telefono, c.direccion
            FROM pedido p
            INNER JOIN cliente c ON p.cliente_id = c.id
            """;

        final String sql = s + " WHERE p.id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                conectado = true;
                if (rs.next())
                {
                    return mapPedido(con, rs);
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
    public void insertar(Pedido pedido) throws PersistenciaException
    {
        final String sqlPedido = """
                INSERT INTO pedido (cliente_id, fecha_pedido, estado, total, valor)
                VALUES (?, ?, ?, ?, ?)
                """;

        final String sqlDetalle = """
                INSERT INTO detalle_pedido (pedido_id, producto_id, stock, precio_unitario)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection())
        {
            final Integer idPedidoGenerado;

            try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setInt(1, pedido.getIdCliente());
                ps.setObject(2, pedido.getFecha());
                ps.setString(3, pedido.getEstado());
                ps.setInt(4, pedido.getCantidad());
                ps.setInt(5, pedido.getPrecioFinal());
                // Se verifica que la insercion del pedido afecto una fila
                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas < 1) {
                    System.out.println("Advertencia: el insert del Pedido no afecto ninguna fila.");
                }

                try (ResultSet key = ps.getGeneratedKeys())
                {
                    if (!key.next())
                    {
                        throw new SQLException("No se pudo obtener el ID generado.");
                    }
                    idPedidoGenerado = key.getInt(1);
                }
            }

            if (pedido.getProductos() == null || pedido.getProductos().isEmpty())
            {
                throw new SQLException("Id generado vacio o Lista vacia.");
            }

            try (PreparedStatement psDet = con.prepareStatement(sqlDetalle))
            {
                for (Producto producto : pedido.getProductos())
                {
                    psDet.setInt(1, idPedidoGenerado);
                    psDet.setInt(2, producto.getId());
                    psDet.setInt(3, 1);
                    psDet.setInt(4, producto.getPrecioFinal());
                    psDet.addBatch();
                }
                // Se verifica que todas las filas del detalle se insertaron
                int[] resultado = psDet.executeBatch();
                if (resultado.length != pedido.getProductos().size()) {
                    System.out.println("Advertencia: no se insertaron todos los detalles del pedido.");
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
    public void actualizar(Pedido pedido) throws PersistenciaException
    {
        final String sql = """
                UPDATE pedido
                SET cliente_id = ?, fecha_pedido = ?, estado = ?, total = ?, valor = ?
                WHERE id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, pedido.getIdCliente());
            ps.setObject(2, pedido.getFecha());
            ps.setString(3, pedido.getEstado());
            ps.setInt(4, pedido.getCantidad());
            ps.setInt(5, pedido.getPrecioFinal());
            ps.setInt(6, pedido.getId());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: el update del Pedido " + pedido.getId() + " no afecto ninguna fila.");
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
        final String sql = "DELETE FROM pedido WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: no se encontro el Pedido " + id + " para eliminarlo.");
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    private Pedido mapPedido(Connection con, ResultSet rs) throws SQLException
    {
        Integer pedidoId = rs.getInt("id");

        Cliente cliente = new Cliente(
                rs.getInt("cliente_id"),
                rs.getString("rut") + "-" + rs.getString("dv_rut"),
                rs.getString("cliente_nombre"),
                rs.getString("correo"),
                rs.getInt("telefono"),
                rs.getString("direccion")
        );

        ArrayList<Producto> productos = new ArrayList<>();
        productos.addAll(listarProductosPedido(con, pedidoId));

        return new Pedido(
                pedidoId,
                cliente.getId(),
                productos,
                rs.getObject("fecha_pedido", LocalDate.class),
                rs.getString("estado")
        );
    }

    private List<Producto> listarProductosPedido(Connection con, int pedidoId) throws SQLException
    {
        List<Producto> productos = new ArrayList<>();
        final String sql = "SELECT producto_id FROM detalle_pedido WHERE pedido_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, pedidoId);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    Producto producto = productoDao.buscarPorId(rs.getInt("producto_id"));
                    if (producto != null)
                    {
                        productos.add(producto);
                    }
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
                throw new PersistenciaException(e.getMessage());
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return productos;
    }
}