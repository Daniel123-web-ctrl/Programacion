package sistema;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Datos del usuario que inició sesión. */
public record Sesion(int id, String login, String perfil) {

    /** Devuelve la sesión si las credenciales son válidas, o null si no lo son. */
    public static Sesion iniciar(String login, String clave) throws SQLException {
        String sql = """
            SELECT u.id, u.perfil
            FROM ropa.Usuario u
            JOIN ropa.Empleado e ON e.id = u.empleado_id
            WHERE u.login = ?
              AND u.clave_hash = HASHBYTES('SHA2_256', CAST(? AS VARCHAR(100)))
              AND e.estado = 'ACTIVO'
            """;
        try (Connection cn = Datos.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Sesion(rs.getInt(1), login, rs.getString(2)) : null;
            }
        }
    }
}