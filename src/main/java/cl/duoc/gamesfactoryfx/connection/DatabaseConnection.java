package cl.duoc.gamesfactoryfx.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Conexion con la base de datos (XAMPP)
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/gamesfactoryfx";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Devuelve una conexion nueva cada vez que la piden
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Cierra una conexion de forma segura.
     * La usan los flujos que necesitan liberar el recurso de manera explicita;
     * el resto usa try-with-resources y el SGBD la libera solo al salir del bloque.
     */
    public static void close(Connection con) {
        if (con != null) {
            try {
                con.close();
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
