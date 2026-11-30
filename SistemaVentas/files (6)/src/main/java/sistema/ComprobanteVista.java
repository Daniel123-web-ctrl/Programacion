package sistema;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/** Muestra una boleta o factura con formato de comprobante y permite imprimirla. */
public class ComprobanteVista extends JDialog {

    // Datos de la tienda: cámbialos por los tuyos.
    private static final String TIENDA = "TIENDA DE ROPA";
    private static final String RUC_TIENDA = "20000000001";
    private static final String DIRECCION = "Lima, Perú";
    private static final BigDecimal IGV = new BigDecimal("1.18");

    private final JEditorPane visor = new JEditorPane();

    /** Abre el comprobante de la venta indicada. */
    public static void mostrar(Component padre, int ventaId) {
        try {
            new ComprobanteVista(padre, ventaId, cargarHtml(ventaId)).setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(padre, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ComprobanteVista(Component padre, int ventaId, String html) {
        super(SwingUtilities.getWindowAncestor(padre), "Comprobante N.º " + ventaId,
                ModalityType.APPLICATION_MODAL);
        visor.setContentType("text/html");
        visor.setEditable(false);
        visor.setBackground(Color.WHITE);
        visor.setText(html);
        visor.setCaretPosition(0);

        JButton btnImprimir = new JButton("Imprimir");
        btnImprimir.addActionListener(e -> {
            try {
                visor.print();   // abre el diálogo de impresión (también permite "Guardar como PDF")
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo imprimir",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botones.add(btnImprimir);
        botones.add(btnCerrar);

        add(new JScrollPane(visor), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(640, 720));
        pack();
        setLocationRelativeTo(padre);
    }

    /** Lee la venta de la base de datos y arma el comprobante. */
    private static String cargarHtml(int ventaId) throws SQLException {
        String sqlCab = """
            SELECT v.fecha, v.tipo_comprobante, v.total, c.tipo_doc, c.documento, c.nombre, u.login
            FROM ropa.Venta v
            JOIN ropa.Cliente c ON c.id = v.cliente_id
            JOIN ropa.Usuario u ON u.id = v.usuario_id
            WHERE v.id = ?
            """;
        String sqlDet = "SELECT descripcion, cantidad, precio_aplicado, subtotal "
                + "FROM ropa.DetalleVenta WHERE venta_id = ? ORDER BY id";
        try (Connection cn = Datos.conectar();
             PreparedStatement cab = cn.prepareStatement(sqlCab);
             PreparedStatement det = cn.prepareStatement(sqlDet)) {
            cab.setInt(1, ventaId);
            det.setInt(1, ventaId);
            try (ResultSet rc = cab.executeQuery(); ResultSet rd = det.executeQuery()) {
                if (!rc.next()) {
                    throw new SQLException("No se encontró la venta N.º " + ventaId);
                }
                List<String[]> lineas = new ArrayList<>();
                while (rd.next()) {
                    lineas.add(new String[] {
                        rd.getString(1), String.valueOf(rd.getInt(2)),
                        dinero(rd.getBigDecimal(3)), dinero(rd.getBigDecimal(4))});
                }
                String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(rc.getTimestamp(1));
                return html(ventaId, rc.getString(2), fecha, rc.getString(4), rc.getString(5),
                        rc.getString(6), rc.getString(7), lineas, rc.getBigDecimal(3));
            }
        }
    }

    /** Arma el HTML del comprobante (no usa la base de datos). */
    static String html(int id, String tipo, String fecha, String tipoDoc, String documento,
                       String cliente, String cajero, List<String[]> lineas, BigDecimal total) {
        boolean factura = "FACTURA".equals(tipo);
        String titulo = factura ? "FACTURA" : "BOLETA DE VENTA";
        String serie = (factura ? "F001-" : "B001-") + String.format("%08d", id);

        BigDecimal gravada = total.divide(IGV, 2, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(gravada);

        StringBuilder filas = new StringBuilder();
        for (String[] l : lineas) {
            filas.append("<tr><td align='center'>").append(l[1]).append("</td><td>")
                 .append(esc(l[0])).append("</td><td align='right'>").append(l[2])
                 .append("</td><td align='right'>").append(l[3]).append("</td></tr>");
        }

        return "<html><body style='font-family:SansSerif; font-size:12px; margin:14px'>"
            // Encabezado: datos de la tienda y recuadro con el tipo y número
            + "<table width='100%' cellpadding='4'><tr>"
            + "<td width='58%' valign='top'><font size='5'><b>" + TIENDA + "</b></font><br>"
            + "Venta de prendas de vestir<br>" + DIRECCION + "</td>"
            + "<td width='42%'><table border='2' width='100%' cellpadding='7'><tr>"
            + "<td align='center'><b>R.U.C. " + RUC_TIENDA + "</b><br><br>"
            + "<font size='4'><b>" + titulo + "</b></font><br><br>"
            + "<b>" + serie + "</b></td></tr></table></td></tr></table><br>"
            // Datos del cliente
            + "<table border='1' width='100%' cellpadding='5' cellspacing='0'>"
            + fila(factura ? "Razón social:" : "Señor(es):", esc(cliente))
            + fila(("RUC".equals(tipoDoc) ? "R.U.C.:" : "D.N.I.:"), esc(documento))
            + fila("Fecha de emisión:", fecha)
            + fila("Atendido por:", esc(cajero))
            + fila("Moneda:", "SOLES (S/)")
            + "</table><br>"
            // Detalle
            + "<table border='1' width='100%' cellpadding='5' cellspacing='0'>"
            + "<tr bgcolor='#dddddd'><td align='center' width='10%'><b>CANT.</b></td>"
            + "<td><b>DESCRIPCIÓN</b></td><td align='right' width='18%'><b>P. UNIT.</b></td>"
            + "<td align='right' width='18%'><b>IMPORTE</b></td></tr>"
            + filas + "</table><br>"
            // Totales
            + "<table width='100%'><tr><td width='55%'></td><td width='45%'>"
            + "<table border='1' width='100%' cellpadding='5' cellspacing='0'>"
            + "<tr><td>Op. gravada S/</td><td align='right'>" + dinero(gravada) + "</td></tr>"
            + "<tr><td>IGV (18%) S/</td><td align='right'>" + dinero(igv) + "</td></tr>"
            + "<tr bgcolor='#dddddd'><td><b>IMPORTE TOTAL S/</b></td><td align='right'><b>"
            + dinero(total) + "</b></td></tr></table></td></tr></table><br>"
            + "<b>SON:</b> " + enLetras(total) + "<br><br><hr>"
            + "<center><font size='2' color='#666666'>Documento académico de uso interno. "
            + "Sin validez tributaria ante SUNAT.<br>Gracias por su compra.</font></center>"
            + "</body></html>";
    }

    private static String fila(String etiqueta, String valor) {
        return "<tr><td width='28%'><b>" + etiqueta + "</b></td><td>" + valor + "</td></tr>";
    }

    private static String dinero(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ---- Monto en letras: "CIENTO CINCUENTA Y NUEVE CON 90/100 SOLES" ----

    private static final String[] UNIDADES = {"", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE",
        "OCHO", "NUEVE", "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISEIS", "DIECISIETE",
        "DIECIOCHO", "DIECINUEVE", "VEINTE", "VEINTIUNO", "VEINTIDOS", "VEINTITRES", "VEINTICUATRO",
        "VEINTICINCO", "VEINTISEIS", "VEINTISIETE", "VEINTIOCHO", "VEINTINUEVE"};
    private static final String[] DECENAS = {"", "", "", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA",
        "SETENTA", "OCHENTA", "NOVENTA"};
    private static final String[] CENTENAS = {"", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS",
        "QUINIENTOS", "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"};

    static String enLetras(BigDecimal total) {
        BigDecimal t = total.setScale(2, RoundingMode.HALF_UP);
        int enteros = t.intValue();
        int centimos = t.remainder(BigDecimal.ONE).movePointRight(2).intValue();
        return numero(enteros) + " CON " + String.format("%02d", centimos) + "/100 SOLES";
    }

    private static String numero(int n) {
        if (n == 0) {
            return "CERO";
        }
        int miles = n / 1000;
        int resto = n % 1000;
        StringBuilder sb = new StringBuilder();
        if (miles > 0) {
            sb.append(miles == 1 ? "MIL" : menorMil(miles) + " MIL");
            if (resto > 0) {
                sb.append(" ");
            }
        }
        sb.append(menorMil(resto));
        return sb.toString().trim();
    }

    private static String menorMil(int n) {
        if (n == 100) {
            return "CIEN";
        }
        StringBuilder sb = new StringBuilder();
        if (n >= 100) {
            sb.append(CENTENAS[n / 100]);
            n %= 100;
            if (n > 0) {
                sb.append(" ");
            }
        }
        if (n < 30) {
            sb.append(UNIDADES[n]);
        } else {
            sb.append(DECENAS[n / 10]);
            if (n % 10 > 0) {
                sb.append(" Y ").append(UNIDADES[n % 10]);
            }
        }
        return sb.toString().trim();
    }
}