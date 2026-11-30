package sistema;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/** Ejecuta el caso de validación del informe: 2 polos + 1 jean = S/ 159,90. */
public class Prueba {

    public static void main(String[] args) throws Exception {
        // 1) Probar login
        System.out.println("Perfil de 'caja': " + Datos.validar("caja", "caja123"));

        // 2) Registrar la boleta (cliente 1 = DNI, usuario 2 = caja)
        //    Productos: 1 = Polo azul M, 2 = Jean negro 32
        int ventaId = Ventas.registrar(1, 2, "BOLETA", List.of(
                new Ventas.Linea(1, 2, new BigDecimal("35.00")),
                new Ventas.Linea(2, 1, new BigDecimal("89.90"))));
        System.out.println("Venta registrada N.º " + ventaId);

        // 3) Verificar los tres valores del criterio de aceptación
        try (Connection cn = Datos.conectar(); Statement st = cn.createStatement()) {
            System.out.println("\n-- Total del comprobante (esperado 159,90)");
            try (ResultSet rs = st.executeQuery("SELECT total FROM ropa.Venta WHERE id = " + ventaId)) {
                while (rs.next()) System.out.println(rs.getBigDecimal(1));
            }
            System.out.println("\n-- Stock final (esperado 22, 11 y 8)");
            try (ResultSet rs = st.executeQuery("SELECT sku, stock FROM ropa.Producto ORDER BY id")) {
                while (rs.next()) System.out.println(rs.getString(1) + " -> " + rs.getInt(2));
            }
            System.out.println("\n-- Movimientos de la venta (esperado -2 y -1)");
            try (ResultSet rs = st.executeQuery(
                    "SELECT producto_id, tipo, cantidad FROM ropa.Movimiento WHERE venta_id = " + ventaId)) {
                while (rs.next()) {
                    System.out.println("producto " + rs.getInt(1) + " " + rs.getString(2) + " " + rs.getInt(3));
                }
            }
        }
    }
}
