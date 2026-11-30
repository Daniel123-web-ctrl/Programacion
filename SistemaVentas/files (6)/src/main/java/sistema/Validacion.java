package sistema;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class Validacion {

    public static void main(String[] args) throws Exception {
        System.out.println("admin -> " + Datos.validar("admin", "admin123"));
        System.out.println("caja  -> " + Datos.validar("caja", "caja123"));

        try {
            Ventas.registrar(1, 2, "BOLETA", List.of(
                    new Ventas.Linea(1, 1, new BigDecimal("30.00"))));
            System.out.println("ERROR: la venta con precio desactualizado NO fue rechazada");
        } catch (IllegalStateException e) {
            System.out.println("OK, venta rechazada: " + e.getMessage());
        }

        try {
            Ventas.registrar(1, 2, "FACTURA", List.of(
                    new Ventas.Linea(1, 1, new BigDecimal("35.00"))));
            System.out.println("ERROR: la factura a un cliente con DNI NO fue rechazada");
        } catch (IllegalStateException e) {
            System.out.println("OK, factura rechazada: " + e.getMessage());
        }

        try (Connection cn = Datos.conectar(); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT sku, stock FROM ropa.Producto ORDER BY id")) {
            System.out.println("\nStock actual (debe seguir 22, 11 y 8):");
            while (rs.next()) System.out.println(rs.getString(1) + " -> " + rs.getInt(2));
        }
    }
}