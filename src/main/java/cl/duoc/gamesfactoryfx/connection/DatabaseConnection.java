package cl.duoc.gamesfactoryfx.connection; // paquete de la conexion a la base de datos

import java.sql.Connection; // el objeto de conexion
import java.sql.DriverManager; // el que abre las conexiones
import java.sql.SQLException; // el error cuando la base no responde

// Conexion con la base de datos (XAMPP)
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/gamesfactoryfx"; // la ruta de la base local
    private static final String USER = "root"; // usuario de XAMPP
    private static final String PASSWORD = ""; // contraseña (sin contraseña)

    // Devuelve una conexion nueva cada vez que la piden
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD); // abre la conexion y la entrega
    }

    /**
     * Cierra una conexion de forma segura.
     * La usan los flujos que necesitan liberar el recurso de manera explicita;
     * el resto usa try-with-resources y el SGBD la libera solo al salir del bloque.
     */
    public static void close(Connection con) {
        if (con != null) { // solo si hay algo para cerrar
            try {
                con.close(); // la cierra
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
