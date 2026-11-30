package sistema;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Pantalla de caja: elegir cliente, armar el carrito y emitir el comprobante. */
public class Caja extends JPanel {

    /** Elemento de un combo: lo que se ve (texto) y los datos que se necesitan. */
    private record Item(int id, String descripcion, String texto, BigDecimal precio) {
        @Override
        public String toString() {
            return texto;
        }
    }

    private final Sesion sesion;
    private final JComboBox<Item> cmbCliente = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] {"BOLETA", "FACTURA"});
    private final JComboBox<Item> cmbProducto = new JComboBox<>();
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"Prenda", "Cant.", "Precio S/", "Subtotal S/"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblTotal = new JLabel("Total: S/ 0.00");
    private final List<Ventas.Linea> carrito = new ArrayList<>();

    public Caja(Sesion sesion) {
        this.sesion = sesion;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Datos de la venta
        JPanel datos = new JPanel(new GridLayout(0, 2, 8, 8));
        datos.add(new JLabel("Cliente:"));
        datos.add(cmbCliente);
        datos.add(new JLabel("Comprobante:"));
        datos.add(cmbTipo);
        datos.add(new JLabel("Prenda:"));
        datos.add(cmbProducto);
        datos.add(new JLabel("Cantidad:"));
        datos.add(spnCantidad);

        JButton btnAgregar = new JButton("Agregar al carrito");
        btnAgregar.addActionListener(e -> agregar());
        JPanel arriba = new JPanel(new BorderLayout(0, 8));
        arriba.add(datos, BorderLayout.CENTER);
        arriba.add(btnAgregar, BorderLayout.SOUTH);

        // Carrito
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(24);

        // Botones y total
        JButton btnQuitar = new JButton("Quitar seleccionada");
        btnQuitar.addActionListener(e -> quitar());
        JButton btnConfirmar = new JButton("Confirmar venta");
        btnConfirmar.addActionListener(e -> confirmar());
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        JPanel abajo = new JPanel(new BorderLayout());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.add(btnQuitar);
        botones.add(btnConfirmar);
        abajo.add(botones, BorderLayout.WEST);
        abajo.add(lblTotal, BorderLayout.EAST);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);

        cargarClientes();
        cargarProductos();
    }

    private void cargarClientes() {
        String sql = "SELECT id, tipo_doc + ' ' + documento + ' - ' + nombre FROM ropa.Cliente ORDER BY nombre";
        try (Connection cn = Datos.conectar(); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            cmbCliente.removeAllItems();
            while (rs.next()) {
                cmbCliente.addItem(new Item(rs.getInt(1), rs.getString(2), rs.getString(2), null));
            }
        } catch (SQLException e) {
            error(e.getMessage());
        }
    }

    private void cargarProductos() {
        String sql = "SELECT id, nombre + ' ' + talla + ' ' + color, precio, stock "
                + "FROM ropa.Producto WHERE activo = 1 AND stock > 0 ORDER BY nombre, talla";
        try (Connection cn = Datos.conectar(); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            cmbProducto.removeAllItems();
            while (rs.next()) {
                String descripcion = rs.getString(2);
                BigDecimal precio = rs.getBigDecimal(3);
                String texto = descripcion + "  -  S/ " + precio.toPlainString()
                        + "  (stock " + rs.getInt(4) + ")";
                cmbProducto.addItem(new Item(rs.getInt(1), descripcion, texto, precio));
            }
        } catch (SQLException e) {
            error(e.getMessage());
        }
    }

    private void agregar() {
        Item producto = (Item) cmbProducto.getSelectedItem();
        if (producto == null) {
            JOptionPane.showMessageDialog(this, "No hay prendas con stock disponible.");
            return;
        }
        int cantidad = (Integer) spnCantidad.getValue();
        carrito.add(new Ventas.Linea(producto.id(), cantidad, producto.precio()));
        modelo.addRow(new Object[] {producto.descripcion(), cantidad, producto.precio(),
            producto.precio().multiply(BigDecimal.valueOf(cantidad))});
        actualizarTotal();
    }

    private void quitar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una línea del carrito.");
            return;
        }
        carrito.remove(fila);
        modelo.removeRow(fila);
        actualizarTotal();
    }

    private void actualizarTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Ventas.Linea l : carrito) {
            total = total.add(l.precioMostrado().multiply(BigDecimal.valueOf(l.cantidad())));
        }
        lblTotal.setText("Total: S/ " + total.setScale(2).toPlainString());
    }

    private void confirmar() {
        Item cliente = (Item) cmbCliente.getSelectedItem();
        if (cliente == null || carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Elige un cliente y agrega al menos una prenda.");
            return;
        }
        String tipo = (String) cmbTipo.getSelectedItem();
        try {
            int ventaId = Ventas.registrar(cliente.id(), sesion.id(), tipo, new ArrayList<>(carrito));
                        ComprobanteVista.mostrar(this, ventaId);
            carrito.clear();
            modelo.setRowCount(0);
            actualizarTotal();
            cargarProductos();   // el stock cambió
        } catch (IllegalStateException e) {
            // Regla de negocio: precio cambiado, sin stock, factura sin RUC...
            JOptionPane.showMessageDialog(this, e.getMessage(), "Venta rechazada", JOptionPane.WARNING_MESSAGE);
            cargarProductos();
        } catch (SQLException e) {
            error(e.getMessage());
        }
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}