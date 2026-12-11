package cl.duoc.gamesfactoryfx.dao.compras;

import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.compras.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class PedidoDaoMySql implements PedidoDao {
    private Boolean conectado;
    // Revisa si la base de datos responde
    public Boolean getConectado() {
        try (Connection con = DatabaseConnection.getConnection();) {
            return true;
        }

        catch (SQLException e) { }

        return false;
    }


    @Override
    public List<Pedido> listarTodos() {
        List<Pedido> pedidos = new ArrayList<>();
        final String SQL = "SELECT id, cliente_id, fecha_pedido, estado, total FROM pedido";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(new Pedido(
                        rs.getInt("id"),
                        rs.getInt("cliente_id"),
                        rs.getObject("fecha_pedido", LocalDate.class),
                        rs.getString("estado")
                        //rs.getString("total")
                ));
            }

            return pedidos;
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Buscar un pedido por su id
    @Override
    public Pedido buscarPorId(int id) {
        final String SQL = "SELECT id, cliente_id, fecha_pedido, estado, total FROM cliente WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                conectado = true;

                if (rs.next()) {
                    return new Pedido(

                    );
                }
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Meter un pedido nuevo
    @Override
    public void insertar(Pedido pedido) {
        final String SQL = "INSERT INTO pedido(cliente_id, fecha_pedido, estado, total) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, 1);
            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Cambiar los datos de un pedido que ya existe
    @Override
    public void actualizar(Pedido pedido) {
        String sql = "UPDATE cliente SET, cliente_id = ?, fecha_pedido = ?, estado = ?, total = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pedido.getIdCliente());

            ps.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Borrar un pedido por su id
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM pedido WHERE id = ?";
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
