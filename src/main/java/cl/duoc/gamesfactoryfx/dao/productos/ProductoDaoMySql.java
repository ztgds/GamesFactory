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


public class ProductoDaoMySql implements ProductoDao {

    private static final int TIPO_CONSOLA = 1;
    private static final int TIPO_JUEGO = 2;
    private static final int TIPO_ACCESORIO = 3;


    private static final String SQL_SELECT_BASE = """
            SELECT p.id, p.id_tipo, p.nombre, p.sku, p.precio_base,
                   p.stock, p.estado, p.usado, p.edicion_especial,
                   COALESCE(j.plataforma_id, a.plataforma_id) AS plataforma_id,
                   pl.nombre AS plataforma_nombre
            FROM producto p
            LEFT JOIN juego j ON p.id = j.id
            LEFT JOIN accesorio a ON p.id = a.id
            LEFT JOIN plataforma pl ON pl.id = COALESCE(j.plataforma_id, a.plataforma_id)
            """;

    private Boolean conectado;
    // Ver si la base de datos responde
    public Boolean getConectado() {
        try (Connection con = DatabaseConnection.getConnection();) {
            return true;
        }

        catch (SQLException e) { }

        return false;
    }

    // Traer la lista completa de productos
    @Override
    public List<Producto> listarTodos() {
        List<Producto> productos = new ArrayList<>();

        final String SQL = "SELECT id, id_tipo, nombre, sku, stock, estado, usado, edicion_especial FROM producto";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapProducto(rs));
            }

            return productos;
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Buscar un producto por su id
    @Override
    public Producto buscarPorId(int id) {
        final String SQL = "SELECT id, id_tipo, nombre, sku, stock, estado, usado, edicion_especial FROM producto FROM cliente WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                conectado = true;

                if (rs.next()) {
                    return mapProducto(rs);
                }
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Meter un producto nuevo a la base de datos
    @Override
    public void insertar(Producto producto) {
        final String SQL = "INSERT INTO producto(nombre) VALUES (?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, producto.getNombre());
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Cambiar los datos de un producto que ya existe
    @Override
    public void actualizar(Producto producto) {
        String sql = "UPDATE cliente SET id_tipo = ?, nombre  = ?, sku  = ?, stock  = ?, estado  = ?, usado  = ?, edicion_especial  = ? FROM producto WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, producto.getIdTipo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getSku());
            ps.setInt(4, producto.getStock());
            ps.setString(5, producto.getEstado());
            ps.setBoolean(6, producto.getUsado());
            ps.setBoolean(7, producto.getEdicionEspecial());

            if (producto.getIdTipo().equals(ProductoConstants.ID_TIPO_JUEGO) || producto.getIdTipo().equals(ProductoConstants.ID_TIPO_ACCESORIO)) {
                //switch ()
                // vrg ahora como lo mapeo
            }


            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Borrar un producto
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM producto WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Crea y retorna un producto en base al resultado de los datos dentro de la base de datos.
     * Mira el id_tipo y devuelve el objeto concreto correcto (Consola, Juego o Accesorio),
     * agregando la plataforma cuando hace falta.
     */
    private Producto mapProducto(ResultSet rs) throws SQLException {
        // Los datos comunes que toda clase de producto trae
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

        // Mira el tipo que guardo la base y arma el objeto que corresponda
        producto = switch (idTipo) {
            case ProductoConstants.ID_TIPO_CONSOLA -> new Consola(
                    id, nombre, sku, precioBase, stock, usado, edicionEspecial
            );
            case ProductoConstants.ID_TIPO_JUEGO -> {
                // Un juego siempre trae su plataforma de la query
                plataforma = new Plataforma(rs.getInt("plataforma_id"), rs.getString("plataforma_nombre"));

                yield new Juego(
                        id, nombre, sku, precioBase, stock, usado, edicionEspecial, plataforma
                );
            }
            case ProductoConstants.ID_TIPO_ACCESORIO -> {
                // Igual que el juego, los accesorios van atados a una plataforma
                plataforma = new Plataforma(rs.getInt("plataforma_id"), rs.getString("plataforma_nombre"));

                yield new Accesorio(
                        id, nombre, sku, precioBase, stock, usado, edicionEspecial, plataforma
                );
            }
            // Tipo que no se reconoce: algo esta roto en la base
            default -> throw new SQLException("Tipo de producto desconocido: " + idTipo);
        };

        return producto;
    }
}
