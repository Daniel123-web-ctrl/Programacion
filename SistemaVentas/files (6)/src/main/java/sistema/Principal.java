
package sistema;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Ventana principal: el menú (pestañas) depende del perfil del usuario. */
public class Principal extends JFrame {

    private static final String SQL_VENTAS = """
        SELECT v.id AS N, v.fecha AS Fecha, v.tipo_comprobante AS Comprobante,
               c.nombre AS Cliente, u.login AS Cajero, v.total AS Total
        FROM ropa.Venta v
        JOIN ropa.Cliente c ON c.id = v.cliente_id
        JOIN ropa.Usuario u ON u.id = v.usuario_id
        """;

    private static final String SQL_INVENTARIO = """
        SELECT sku AS SKU, nombre AS Prenda, talla AS Talla, color AS Color,
               precio AS Precio, stock AS Stock, stock * precio AS Valor
        FROM ropa.Producto WHERE activo = 1 ORDER BY id
        """;

    private static final String SQL_MOVIMIENTOS = """
        SELECT m.id AS N, p.sku AS SKU, m.tipo AS Tipo, m.cantidad AS Cantidad,
               m.motivo AS Motivo, m.venta_id AS Venta, m.fecha AS Fecha
        FROM ropa.Movimiento m
        JOIN ropa.Producto p ON p.id = m.producto_id
        ORDER BY m.id DESC
        """;

    public Principal(Sesion sesion) {
        super("Sistema de ventas - Tienda de ropa");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        boolean admin = "ADMIN".equals(sesion.perfil());

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Caja", new Caja(sesion));

        if (admin) {
            pestanas.addTab("Ventas (todas)",
                    panelTabla(SQL_VENTAS + " ORDER BY v.id DESC"));
            pestanas.addTab("Inventario", panelTabla(SQL_INVENTARIO));
            pestanas.addTab("Movimientos", panelTabla(SQL_MOVIMIENTOS));
        } else {
            pestanas.addTab("Mis ventas",
                    panelTabla(SQL_VENTAS + " WHERE v.usuario_id = ? ORDER BY v.id DESC",
                            sesion.id()));
        }

        // Al cambiar de pestaña se vuelve a consultar la base
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedComponent() instanceof JComponent c
                    && c.getClientProperty("refrescar") instanceof Runnable r) {
                r.run();
            }
        });

        // Encabezado con el usuario y el perfil
        JLabel lblUsuario = new JLabel(
                "Usuario: " + sesion.login() + "   |   Perfil: " + sesion.perfil());

        JButton btnSalir = new JButton("Cerrar sesión");
        btnSalir.addActionListener(e -> {
            dispose();
            new Login().setVisible(true);
        });

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        encabezado.add(lblUsuario, BorderLayout.WEST);
        encabezado.add(btnSalir, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
        setPreferredSize(new Dimension(920, 600));
        pack();
        setLocationRelativeTo(null);
    }

    /** Panel con una tabla que muestra el resultado de una consulta y un botón Actualizar. */
    private static JPanel panelTabla(String sql, Object... parametros) {
        JTable tabla = new JTable();
        tabla.setAutoCreateRowSorter(true);
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(24);

        // En las listas de ventas: doble clic para ver e imprimir el comprobante
        if (sql.contains("FROM ropa.Venta v")) {
            tabla.setToolTipText("Doble clic en una venta para ver el comprobante");

            tabla.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int fila = tabla.rowAtPoint(e.getPoint());

                    if (e.getClickCount() == 2 && fila >= 0) {
                        int modelo = tabla.convertRowIndexToModel(fila);
                        int ventaId = ((Number) tabla.getModel()
                                .getValueAt(modelo, 0)).intValue();

                        ComprobanteVista.mostrar(tabla, ventaId);
                    }
                }
            });
        }

        Runnable cargar = () -> {
            try {
                tabla.setModel(Tablas.consulta(sql, parametros));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        tabla, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        };

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> cargar.run());

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(btnActualizar, BorderLayout.SOUTH);

        panel.putClientProperty("refrescar", cargar);
        cargar.run();

        return panel;
    }
}
