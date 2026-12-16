package cl.duoc.gamesfactoryfx.dao.productos; // paquete de los DAO de productos

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// El DAO de productos: la logica para hablar con las tablas de producto en MySQL
public class ProductoDaoMySql implements ProductoDao
{
    // La consulta que junta producto con su hijo (juego/accesorio) y su plataforma
    final String consulta = """
        SELECT p.id, p.id_tipo, p.nombre, p.sku, p.stock, p.estado,
               p.precio_base, p.usado, p.edicion_especial,
               plataforma.id AS plataforma_id, plataforma.nombre AS plataforma_nombre
        FROM producto p
        LEFT JOIN juego ON juego.id = p.id
        LEFT JOIN accesorio ON accesorio.id = p.id
        LEFT JOIN plataforma ON plataforma.id = COALESCE(juego.plataforma_id, accesorio.plataforma_id)
        """;

    private Boolean conectado; // guarda si la base respondio en la ultima prueba
    public Boolean getConectado() { // saca esa banderita
        try (Connection con = DatabaseConnection.getConnection();) { // abre una conexion nueva
            return true; // si se abrio, esta conectada
        }

        catch (SQLException e) { } // si falla, se cae al catch

        return false; // no se pudo conectar
    }

    @Override
    public List<Producto> listarTodos() throws PersistenciaException { // la lista completa de productos
        List<Producto> productos = new ArrayList<>(); // la lista vacia que se va llenando

        final String sql = consulta; // la consulta guardada arriba

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql); // prepara la consulta
             ResultSet rs = ps.executeQuery()) { // la ejecuta y queda lista el resultado
            while (rs.next()) { // mientras haya filas que leer
                productos.add(mapProducto(rs)); // arma el producto de esa fila
            }

            return productos; // devuelve la lista ya llena
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace(); // deja rastro en consola
            throw new PersistenciaException(e.getMessage()); // lo pasa al de arriba
        }
    }

    @Override
    public Producto buscarPorId(int id) throws PersistenciaException { // sacar un producto por su id
        final String sql = consulta + " WHERE p.id = ?"; // la misma consulta pero filtrada por id

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, id); // pone el id en el lugar del ?

            try (ResultSet rs = ps.executeQuery()) { // ejecuta y queda lista el resultado
                conectado = true; // la base respondio

                if (rs.next()) { // si existe una fila
                    return mapProducto(rs); // arma y devuelve el producto
                }
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return null; // si no hay fila, no hay producto
    }

    @Override
    public List<Producto> buscarPorSku(String sku) throws PersistenciaException { // sacar los productos que comparten sku
        final String sql = consulta + " WHERE p.sku = ?"; // la consulta filtrada por sku
        List<Producto> productos = new ArrayList<>(); // la lista vacia que se va llenando

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setString(1, sku); // pone el sku en el lugar del ?

            try (ResultSet rs = ps.executeQuery()) { // ejecuta y queda lista el resultado
                conectado = true; // la base respondio

                if (rs.next()) { // si existe una fila
                    productos.add(mapProducto(rs)); // lo agrega a la lista
                }
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }

        return !productos.isEmpty() ? productos : null; // si no hay nada devuelve null
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException { // guardar un producto nuevo
        String sql = (""
                + "INSERT INTO producto (id_tipo, nombre, sku, precio_base, stock, estado, usado, edicion_especial) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        ); // la consulta que guarda la fila principal

        try (Connection con = DatabaseConnection.getConnection();) { // abre la conexion
            final Integer idGenerado; // el id que la base le inventa al producto nuevo

            // Pide que al insertar le devuelva el id que genero
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setInt(1, producto.getIdTipo()); // que tipo es
                ps.setString(2, producto.getNombre()); // su nombre
                ps.setString(3, producto.getSku()); // su sku
                ps.setInt(4, producto.getPrecioBase()); // su precio base
                ps.setInt(5, producto.getStock()); // su stock
                ps.setString(6, producto.getEstado()); // su estado
                ps.setBoolean(7, producto.getUsado()); // si esta usado
                ps.setBoolean(8, producto.getEdicionEspecial()); // si es edicion especial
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
                    idGenerado = key.getInt(1); // el id que le toco
                }
            }

            // Juego
            if (producto instanceof Juego juego)
            {
                String sqlJuego = "INSERT INTO juego (id, plataforma_id) VALUES (?, ?)"; // la fila hijo del juego
                try (PreparedStatement psJuego = con.prepareStatement(sqlJuego))
                {
                    psJuego.setInt(1, idGenerado); // lo amarra al producto nuevo
                    psJuego.setInt(2, juego.getPlataforma().getId()); // su plataforma
                    if (psJuego.executeUpdate() < 1) {
                        System.out.println("Advertencia: no se inserto la fila hijo de juego.");
                    }
                }
            }
            // Accesorio
            else if (producto instanceof Accesorio accesorio)
            {
                String sqlAcc = "INSERT INTO accesorio (id, plataforma_id) VALUES (?, ?)"; // la fila hijo del accesorio
                try (PreparedStatement psAccesorio = con.prepareStatement(sqlAcc))
                {
                    psAccesorio.setInt(1, idGenerado); // lo amarra al producto nuevo
                    psAccesorio.setInt(2, accesorio.getPlataforma().getId()); // su plataforma
                    if (psAccesorio.executeUpdate() < 1) {
                        System.out.println("Advertencia: no se inserto la fila hijo de accesorio.");
                    }
                }
            }
            // Consola
            else if (producto instanceof Consola)
            {
                String sqlConsola = "INSERT INTO consola (id) VALUES (?)"; // la fila hijo de la consola
                try (PreparedStatement psConsola = con.prepareStatement(sqlConsola))
                {
                    psConsola.setInt(1, idGenerado); // lo amarra al producto nuevo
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
    public void actualizar(Producto producto) throws PersistenciaException { // editar un producto que ya existe
        String sql = (""
                + "UPDATE producto "
                + "SET id_tipo = ?, nombre = ?, sku = ?, precio_base = ?, stock = ?, estado = ?, usado = ?, edicion_especial = ? "
                + "WHERE id = ?"
        ); // la consulta que edita la fila principal

        try (Connection con = DatabaseConnection.getConnection())
        {
            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, producto.getIdTipo()); // el tipo
                ps.setString(2, producto.getNombre()); // el nombre
                ps.setString(3, producto.getSku()); // el sku
                ps.setInt(4, producto.getPrecioBase()); // el precio base
                ps.setInt(5, producto.getStock()); // el stock
                ps.setString(6, producto.getEstado()); // el estado
                ps.setBoolean(7, producto.getUsado()); // si esta usado
                ps.setBoolean(8, producto.getEdicionEspecial()); // si es edicion especial
                ps.setInt(9, producto.getId()); // en que producto se aplica
                int filasAfectadas = ps.executeUpdate(); // lo guarda y cuenta las filas
                if (filasAfectadas < 1) {
                    System.out.println("Advertencia: el update del Producto " + producto.getId() + " no afecto ninguna fila.");
                }
            }

            // Producto de tipo Juego
            if (producto instanceof Juego juego)
            {
                String sqlJuego = "UPDATE juego SET plataforma_id = ? WHERE id = ?"; // edita la fila hijo del juego
                try (PreparedStatement psJuego = con.prepareStatement(sqlJuego))
                {
                    psJuego.setInt(1, juego.getPlataforma().getId()); // la plataforma nueva
                    psJuego.setInt(2, juego.getId()); // en que juego se aplica
                    psJuego.executeUpdate();
                }
            }
            else if (producto instanceof Accesorio accesorio)
            {
                String sqlAcc = "UPDATE accesorio SET plataforma_id = ? WHERE id = ?"; // edita la fila hijo del accesorio
                try (PreparedStatement psAccesorio = con.prepareStatement(sqlAcc))
                {
                    psAccesorio.setInt(1, accesorio.getPlataforma().getId()); // la plataforma nueva
                    psAccesorio.setInt(2, accesorio.getId()); // en que accesorio se aplica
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
    public void eliminar(int id) throws PersistenciaException { // borrar un producto por su id
        String sql = "DELETE FROM producto WHERE id = ?"; // la consulta de borrado
        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, id); // el id a borrar
            int filasAfectadas = ps.executeUpdate(); // lo borra y cuenta las filas
            if (filasAfectadas < 1) {
                System.out.println("Advertencia: no se encontro el Producto " + id + " para eliminarlo.");
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
            throw new PersistenciaException(e.getMessage());
        }
    }

    @Override
    public void actualizarEstados() { // refresca el estado de todos los productos en la base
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

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.executeUpdate(); // la corre
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();
        }
    }

    /**
     * Crea y retorna un producto en base al resultado de los datos dentro de la base de datos.
     */
    private Producto mapProducto(ResultSet rs) throws SQLException { // arma el producto de una fila
        Integer id = rs.getInt("id"); // su id
        Integer idTipo = rs.getInt("id_tipo"); // de que tipo es
        String nombre = rs.getString("nombre"); // su nombre

        String sku = rs.getString("sku"); // su sku completo
        sku = sku.substring(sku.indexOf('-') + 1); // lo deja solo con el numero (sin el prefijo)

        Integer precioBase = rs.getInt("precio_base"); // su precio base
        Integer stock = rs.getInt("stock"); // su stock
        Boolean usado = rs.getBoolean("usado"); // si esta usado
        Boolean edicionEspecial = rs.getBoolean("edicion_especial"); // si es edicion especial

        Producto producto; // el producto que se va a armar
        Plataforma plataforma; // la plataforma de juegos y accesorios

        // Segun el tipo, arma el producto correcto
        producto = switch (idTipo) {
            case ProductoConstants.ID_TIPO_CONSOLA -> new Consola( // es consola
                    id, nombre, sku, precioBase, stock, usado, edicionEspecial
            );
            case ProductoConstants.ID_TIPO_JUEGO -> { // es juego
                plataforma = new Plataforma(rs.getInt("plataforma_id"), rs.getString("plataforma_nombre")); // su plataforma

                yield new Juego(
                        id, nombre, sku, precioBase, stock, usado, edicionEspecial, plataforma
                );
            }
            case ProductoConstants.ID_TIPO_ACCESORIO -> { // es accesorio
                plataforma = new Plataforma(rs.getInt("plataforma_id"), rs.getString("plataforma_nombre")); // su plataforma

                yield new Accesorio(
                        id, nombre, sku, precioBase, stock, usado, edicionEspecial, plataforma
                );
            }
            default -> throw new SQLException("Tipo de producto desconocido: " + idTipo); // tipo que no existe
        };

        producto.setEstado(rs.getString("estado")); // le pone su estado

        return producto; // lo devuelve
    }
}
