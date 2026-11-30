package sistema;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Abre conexiones a SQL Server y valida credenciales. */
public class Datos {

    // Ajusta estos valores a tu instalación (o define variables de entorno).
    private static final String URL = System.getenv().getOrDefault("VENTAS_URL",
            "jdbc:sqlserver://localhost:1433;databaseName=Sistema_Ventas;"
            + "encrypt=true;trustServerCertificate=true");
    private static final String USUARIO = System.getenv().getOrDefault("VENTAS_USER", "ventas");
private static final String CLAVE = System.getenv().getOrDefault("VENTAS_PASS", "Ventas123!");

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Devuelve el perfil ("ADMIN" o "CAJA") si las credenciales son válidas, o null. */
    public static String validar(String login, String clave) throws SQLException {
        String sql = """
            SELECT u.perfil
            FROM ropa.Usuario u
            JOIN ropa.Empleado e ON e.id = u.empleado_id
            WHERE u.login = ?
              AND u.clave_hash = HASHBYTES('SHA2_256', CAST(? AS VARCHAR(100)))
              AND e.estado = 'ACTIVO'
            """;
        try (Connection cn = conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("perfil") : null;
            }
        }
    }
}
