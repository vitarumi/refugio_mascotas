package cl.duoc.refugio.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Clase centralizada que guarda los datos de conexión y administra la comunicación con Oracle
public class ConexionBD {

    // Aquí van los datos de conexión del PC que se esté usando
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String USER = "SYSTEM";
    private static final String PASSWORD = "777";

    // Constructor privado para evitar que se creen instancias innecesarias de esta clase
    private ConexionBD() {
    }

    // Abre y devuelve una conexión nueva a la base de datos Oracle
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Cierra la conexión recibida si es que sigue abierta
    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
