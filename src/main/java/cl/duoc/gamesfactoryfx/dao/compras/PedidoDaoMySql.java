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

// El DAO de pedidos: la logica para hablar con las tablas de pedido y su detalle en MySQL
public class PedidoDaoMySql implements PedidoDao
{
    private final ProductoDao productoDao = new ProductoDaoMySql(); // para sacar los productos de cada detalle

    private Boolean conectado; // guarda si la base respondio en la ultima prueba

    @Override
    public Boolean getConectado() { // saca esa banderita
        try (Connection con = DatabaseConnection.getConnection()) { // abre una conexion nueva
            conectado = true; // si se abrio, esta conectada
            return true;
        }
        catch (SQLException e) { // si fallo, se cae al catch
            conectado = false;
            return false;
        }
    }

    @Override
    public List<Pedido> listarTodos() throws PersistenciaException { // la lista completa de pedidos
        final String sql = """
            SELECT p.id, p.cliente_id, p.fecha_pedido, p.estado, p.total,
                   c.rut, c.dv_rut, c.nombre AS cliente_nombre, c.correo, c.telefono, c.direccion
            FROM pedido p
            INNER JOIN cliente c ON p.cliente_id = c.id
            """; // junta el pedido con los datos de su cliente

        List<Pedido> pedidos = new ArrayList<>(); // la lista vacia que se va llenando

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql); // prepara la consulta
             ResultSet rs = ps.executeQuery()) { // la ejecuta y queda lista el resultado
            conectado = true; // la base respondio
            while (rs.next()) { // mientras haya filas que leer
                pedidos.add(mapPedido(con, rs)); // arma el pedido de esa fila
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace(); // deja rastro en consola
            throw new PersistenciaException(e.getMessage()); // lo pasa al de arriba
        }

        return pedidos; // devuelve la lista ya llena
    }

    @Override
    public Pedido buscarPorId(int id) throws PersistenciaException { // sacar un pedido por su id
        final String s = """
            SELECT p.id, p.cliente_id, p.fecha_pedido, p.estado, p.total,
                   c.rut, c.dv_rut, c.nombre AS cliente_nombre, c.correo, c.telefono, c.direccion
            FROM pedido p
            INNER JOIN cliente c ON p.cliente_id = c.id
            """; // la misma consulta del listado

        final String sql = s + " WHERE p.id = ?"; // pero filtrada por id

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, id); // pone el id en el lugar del ?

            try (ResultSet rs = ps.executeQuery()) { // ejecuta y queda lista el resultado
                conectado = true; // la base respondio
                if (rs.next()) { // si existe una fila
                    return mapPedido(con, rs); // arma y devuelve el pedido
                }
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return null; // si no hay fila, no hay pedido
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException { // guardar un pedido nuevo con su detalle
        final String sqlPedido = """
                INSERT INTO pedido (cliente_id, fecha_pedido, estado, total, valor)
                VALUES (?, ?, ?, ?, ?)
                """; // la consulta que guarda la fila del pedido

        final String sqlDetalle = """
                INSERT INTO detalle_pedido (pedido_id, producto_id, stock, precio_unitario)
                VALUES (?, ?, ?, ?)
                """; // la consulta que guarda cada item del pedido

        try (Connection con = DatabaseConnection.getConnection()) { // abre la conexion
            final Integer idPedidoGenerado; // el id que la base le inventa al pedido nuevo

            // Pide que al insertar le devuelva el id que genero
            try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setInt(1, pedido.getIdCliente()); // de que cliente es
                ps.setObject(2, pedido.getFecha()); // cuando se hizo
                ps.setString(3, pedido.getEstado()); // su estado
                ps.setInt(4, pedido.getCantidad()); // cuantos items trae
                ps.setInt(5, pedido.getPrecioFinal()); // a cuanto totaliza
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
                    idPedidoGenerado = key.getInt(1); // el id que le toco
                }
            }

            if (pedido.getProductos() == null || pedido.getProductos().isEmpty()) { // si no trae items no hay detalle que guardar
                throw new SQLException("Id generado vacio o Lista vacia.");
            }

            // Guarda todos los items del pedido en un solo lote
            try (PreparedStatement psDet = con.prepareStatement(sqlDetalle))
            {
                for (Producto producto : pedido.getProductos()) { // fila por fila
                    psDet.setInt(1, idPedidoGenerado); // a que pedido pertenece
                    psDet.setInt(2, producto.getId()); // que producto es
                    psDet.setInt(3, 1); // una unidad por producto, no se repiten
                    psDet.setInt(4, producto.getPrecioFinal()); // a cuanto valio
                    psDet.addBatch(); // lo apila para correrlo en un solo lote
                }
                // Se verifica que todas las filas del detalle se insertaron
                int[] resultado = psDet.executeBatch();
                if (resultado.length != pedido.getProductos().size()) {
                    System.out.println("Advertencia: no se insertaron todos los detalles del pedido.");
                }
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException { // editar un pedido que ya existe
        final String sql = """
                UPDATE pedido
                SET cliente_id = ?, fecha_pedido = ?, estado = ?, total = ?, valor = ?
                WHERE id = ?
                """; // la consulta que edita la fila del pedido

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, pedido.getIdCliente()); // de que cliente es
            ps.setObject(2, pedido.getFecha()); // cuando se hizo
            ps.setString(3, pedido.getEstado()); // su estado
            ps.setInt(4, pedido.getCantidad()); // cuantos items trae
            ps.setInt(5, pedido.getPrecioFinal()); // a cuanto totaliza
            ps.setInt(6, pedido.getId()); // en que pedido se aplica
            int filasAfectadas = ps.executeUpdate(); // lo guarda y cuenta las filas
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: el update del Pedido " + pedido.getId() + " no afecto ninguna fila.");
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException { // borrar un pedido por su id
        final String sql = "DELETE FROM pedido WHERE id = ?"; // la consulta de borrado

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, id); // el id a borrar
            int filasAfectadas = ps.executeUpdate(); // lo borra y cuenta las filas
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: no se encontro el Pedido " + id + " para eliminarlo.");
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    // Arma el pedido a partir de la fila del resultado
    private Pedido mapPedido(Connection con, ResultSet rs) throws SQLException
    {
        Integer pedidoId = rs.getInt("id"); // el id del pedido

        // Arma el cliente del pedido
        Cliente cliente = new Cliente(
                rs.getInt("cliente_id"), // a que cliente pertenece
                rs.getString("rut") + "-" + rs.getString("dv_rut"), // su rut con el verificador pegado
                rs.getString("cliente_nombre"), // su nombre
                rs.getString("correo"), // su correo
                rs.getInt("telefono"), // su telefono
                rs.getString("direccion") // su direccion
        );

        ArrayList<Producto> productos = new ArrayList<>(); // la lista de items que trae el pedido
        productos.addAll(listarProductosPedido(con, pedidoId)); // los saca de la tabla de detalle

        return new Pedido(
                pedidoId, // su id
                cliente.getId(), // el id del cliente
                productos, // sus items
                rs.getObject("fecha_pedido", LocalDate.class), // su fecha
                rs.getString("estado") // su estado
        );
    }

    // Saca la lista de productos de un pedido desde su tabla de detalle
    private List<Producto> listarProductosPedido(Connection con, int pedidoId) throws SQLException
    {
        List<Producto> productos = new ArrayList<>(); // la lista vacia que se va llenando
        final String sql = "SELECT producto_id FROM detalle_pedido WHERE pedido_id = ?"; // los ids de los items del pedido

        try (PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, pedidoId); // de que pedido

            try (ResultSet rs = ps.executeQuery()) { // ejecuta y queda lista el resultado
                while (rs.next()) { // mientras haya items
                    Producto producto = productoDao.buscarPorId(rs.getInt("producto_id")); // lo busca por su id
                    if (producto != null) { // si existe
                        productos.add(producto); // lo agrega a la lista
                    }
                }
            }
            catch (SQLException e) { // si la base no responde
                e.printStackTrace();
                throw new PersistenciaException(e.getMessage());
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return productos; // devuelve la lista ya llena
    }
}
