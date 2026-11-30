package sistema;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Registra una venta completa en una sola transacción. */
public class Ventas {

    /** Línea del carrito: producto, cantidad y el precio que el cajero vio en pantalla. */
    public record Linea(int productoId, int cantidad, BigDecimal precioMostrado) { }

    /**
     * Comprueba precio y stock vigentes, descuenta unidades, guarda el detalle
     * y registra el movimiento. Si algo falla, revierte toda la venta.
     *
     * @return número de venta generado
     */
    public static int registrar(int clienteId, int usuarioId, String tipoComprobante,
                                List<Linea> carrito) throws SQLException {
        try (Connection cn = Datos.conectar()) {
            cn.setAutoCommit(false);
            try {
                int ventaId = crearCabecera(cn, clienteId, usuarioId, tipoComprobante);
                BigDecimal total = BigDecimal.ZERO;

                for (Linea l : carrito) {
                    // 1) precio vigente (se bloquea la fila hasta el commit)
                    BigDecimal precio;
                    String descripcion;
                    String sqlProd = "SELECT nombre + ' ' + talla + ' ' + color AS descripcion, precio "
                            + "FROM ropa.Producto WITH (UPDLOCK, ROWLOCK) WHERE id = ? AND activo = 1";
                    try (PreparedStatement ps = cn.prepareStatement(sqlProd)) {
                        ps.setInt(1, l.productoId());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalStateException("Prenda no disponible: " + l.productoId());
                            }
                            descripcion = rs.getString("descripcion");
                            precio = rs.getBigDecimal("precio");
                        }
                    }
                    if (precio.compareTo(l.precioMostrado()) != 0) {
                        throw new IllegalStateException("El precio de '" + descripcion
                                + "' cambió. Actualiza el carrito.");
                    }

                    // 2) descuenta stock solo si alcanza
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE ropa.Producto SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                        ps.setInt(1, l.cantidad());
                        ps.setInt(2, l.productoId());
                        ps.setInt(3, l.cantidad());
                        if (ps.executeUpdate() == 0) {
                            throw new IllegalStateException("Stock insuficiente de '" + descripcion + "'.");
                        }
                    }

                    // 3) detalle con precio y descripción aplicados
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO ropa.DetalleVenta (venta_id, producto_id, descripcion, cantidad, precio_aplicado) "
                            + "VALUES (?,?,?,?,?)")) {
                        ps.setInt(1, ventaId);
                        ps.setInt(2, l.productoId());
                        ps.setString(3, descripcion);
                        ps.setInt(4, l.cantidad());
                        ps.setBigDecimal(5, precio);
                        ps.executeUpdate();
                    }

                    // 4) movimiento de salida asociado a la venta
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO ropa.Movimiento (producto_id, tipo, cantidad, motivo, venta_id) "
                            + "VALUES (?, 'SALIDA', ?, 'Venta', ?)")) {
                        ps.setInt(1, l.productoId());
                        ps.setInt(2, l.cantidad());
                        ps.setInt(3, ventaId);
                        ps.executeUpdate();
                    }

                    total = total.add(precio.multiply(BigDecimal.valueOf(l.cantidad())));
                }

                // 5) total del comprobante
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE ropa.Venta SET total = ? WHERE id = ?")) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, ventaId);
                    ps.executeUpdate();
                }

                cn.commit();
                return ventaId;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();   // revierte la venta completa
                throw e;
            }
        }
    }

    private static int crearCabecera(Connection cn, int clienteId, int usuarioId, String tipo)
            throws SQLException {
        // Una factura exige cliente con RUC
        if ("FACTURA".equals(tipo)) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT tipo_doc FROM ropa.Cliente WHERE id = ?")) {
                ps.setInt(1, clienteId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !"RUC".equals(rs.getString(1))) {
                        throw new IllegalStateException("La factura requiere un cliente con RUC.");
                    }
                }
            }
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO ropa.Venta (cliente_id, usuario_id, tipo_comprobante) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, usuarioId);
            ps.setString(3, tipo);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }
}
