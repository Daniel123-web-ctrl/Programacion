package sistema;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

/** Ventana de inicio de sesión. Ejecuta esta clase para abrir la aplicación. */
public class Login extends JFrame {

    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtClave = new JPasswordField(15);

    public Login() {
        super("Ingreso al sistema");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("Sistema de ventas", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitulo = new JLabel("Tienda de ropa", SwingConstants.CENTER);

        JPanel cabecera = new JPanel(new GridLayout(2, 1));
        cabecera.add(titulo);
        cabecera.add(subtitulo);

        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 8));
        campos.add(new JLabel("Usuario:"));
        campos.add(txtUsuario);
        campos.add(new JLabel("Clave:"));
        campos.add(txtClave);

        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.addActionListener(e -> ingresar());
        getRootPane().setDefaultButton(btnIngresar);   // Enter = Ingresar

        JLabel ayuda = new JLabel("Prueba: admin / admin123   o   caja / caja123", SwingConstants.CENTER);
        ayuda.setForeground(Color.GRAY);

        JPanel abajo = new JPanel(new GridLayout(2, 1, 0, 8));
        abajo.add(btnIngresar);
        abajo.add(ayuda);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        contenido.add(cabecera, BorderLayout.NORTH);
        contenido.add(campos, BorderLayout.CENTER);
        contenido.add(abajo, BorderLayout.SOUTH);

        add(contenido);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void ingresar() {
        try {
            Sesion sesion = Sesion.iniciar(txtUsuario.getText().trim(), new String(txtClave.getPassword()));
            if (sesion == null) {
                JOptionPane.showMessageDialog(this, "Usuario o clave incorrectos, o empleado inactivo.",
                        "No se pudo ingresar", JOptionPane.WARNING_MESSAGE);
                txtClave.setText("");
                return;
            }
            new Principal(sesion).setVisible(true);
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "No se pudo conectar con SQL Server:\n" + e.getMessage(),
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorada) {
                // si falla, se usa el aspecto por defecto
            }
            new Login().setVisible(true);
        });
    }
}