package cl.duoc.gamesfactoryfx.dao.clientes;

import cl.duoc.gamesfactoryfx.connection.DatabaseConnection;
import cl.duoc.gamesfactoryfx.dao.PersistenciaException;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ClienteDaoMySql implements ClienteDao {
    private Boolean conectado; // guarda si la base respondio en la ultima prueba
    // Prueba si la base esta respondiendo
    public Boolean getConectado() {
        try (Connection con = DatabaseConnection.getConnection();) { // abre una conexion nueva
            return true; // si se abrio, esta conectada
        }

        catch (SQLException e) { } // si fallo, se cae al catch

        return false; // no se pudo conectar
    }

    // Saca la lista completa de clientes
    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>(); // la lista vacia que se va llenando
        final String SQL = "SELECT id, rut, dv_rut, nombre, correo, telefono, direccion FROM cliente"; // la consulta que saca todos

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(SQL); // prepara la consulta
             ResultSet rs = ps.executeQuery()) { // la ejecuta y queda lista el resultado
            while (rs.next()) { // mientras haya filas que leer
                // Arma el cliente
                clientes.add(new Cliente(
                        rs.getInt("id"), // el id
                        rs.getInt("rut") + "-" + rs.getString("dv_rut"), // el rut con su verificador pegado
                        rs.getString("nombre"), // el nombre
                        rs.getString("correo"), // el correo
                        rs.getInt("telefono"), // el telefono
                        rs.getString("direccion") // la direccion
                ));
            }

            return clientes; // devuelve la lista ya llena
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace(); // deja rastro en consola

            throw new PersistenciaException(e.getMessage()); // lo pasa al de arriba
        }
    }

    // Busca un cliente por su id
    @Override
    public Cliente buscarPorId(int id) throws PersistenciaException {
        final String SQL = "SELECT id, rut, dv_rut, nombre, correo, telefono, direccion FROM cliente WHERE id = ?"; // la consulta que busca por id

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(SQL)) // prepara la consulta
        {
            ps.setInt(1, id); // pone el id en el lugar del ?

            try (ResultSet rs = ps.executeQuery()) // ejecuta y queda lista el resultado
            {
                if (rs.next()) { // si existe una fila
                    return new Cliente(
                            rs.getInt("id"), // el id
                            rs.getInt("rut") + "-" + rs.getString("dv_rut"), // el rut con su verificador pegado
                            rs.getString("nombre"), // el nombre
                            rs.getString("correo"), // el correo
                            rs.getInt("telefono"), // el telefono
                            rs.getString("direccion") // la direccion
                    );
                }
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }

        return null; // si no hay fila, no hay cliente
    }

    // Agregar cliente nuevo
    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        final String SQL = "INSERT INTO cliente(rut, dv_rut, nombre, correo, telefono, direccion) VALUES (?, ?, ?, ?, ?, ?)"; // la consulta de insercion

        // El id lo inventa la base sola, no se le pasa
        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(SQL)) { // prepara la consulta
            ps.setInt(1, cliente.getNumRut()); // el numero del rut
            ps.setString(2, cliente.getDvRut()); // su verificador
            ps.setString(3, cliente.getNombre()); // el nombre
            ps.setString(4, cliente.getCorreo()); // el correo
            ps.setInt(5, cliente.getTelefono()); // el telefono
            ps.setString(6, cliente.getDireccion()); // la direccion
            // Se verifica que la insercion realmente afecto una fila
            int filasAfectadas = ps.executeUpdate(); // lo guarda y cuenta las filas
            if (filasAfectadas < 1) { // si no se guardo nada
                System.out.println("Advertencia: el insert de Cliente no afecto ninguna fila.");
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }

    // Cambiar los datos de un cliente que ya existe
    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre = ?, correo = ?, telefono = ?, direccion = ? WHERE id = ?"; // la consulta de edicion

        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setString(1, cliente.getNombre()); // el nombre nuevo
            ps.setString(2, cliente.getCorreo()); // el correo nuevo
            ps.setInt(3, cliente.getTelefono()); // el telefono nuevo
            ps.setString(4, cliente.getDireccion()); // la direccion nueva
            ps.setInt(5, cliente.getId()); // en que cliente se aplica
            int filasAfectadas = ps.executeUpdate(); // lo guarda y cuenta las filas
            if (filasAfectadas < 1) { // si no se edito nada
                System.out.println("Advertencia: el update del Cliente " + cliente.getId() + " no afecto ninguna fila.");
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }
    // Borrar un cliente
    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?"; // la consulta de borrado
        try (Connection con = DatabaseConnection.getConnection(); // abre la conexion
             PreparedStatement ps = con.prepareStatement(sql)) { // prepara la consulta
            ps.setInt(1, id); // el id a borrar
            int filasAfectadas = ps.executeUpdate(); // lo borra y cuenta las filas
            if (filasAfectadas < 1) { // si no se encontro nada para borrar
                System.out.println("Advertencia: no se encontro el Cliente " + id + " para eliminarlo.");
            }
        }
        catch (SQLException e) { // si la base no responde
            e.printStackTrace();

            throw new PersistenciaException(e.getMessage());
        }
    }
}
