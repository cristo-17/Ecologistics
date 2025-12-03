package com.ecologistics.view;

import com.ecologistics.controller.UsuarioController;
import com.ecologistics.model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Interfaz de Autenticación (Entry Point). Primera capa de seguridad visual.
 * Captura credenciales y delega la validación al Controlador. Implementa
 * personalización gráfica (Gradients) para reforzar la identidad corporativa.
 */
public class LoginView extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass; // Componente especializado para enmascarar input sensible
    private JButton btnLogin;

    public LoginView() {
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("EcoLogistics - Acceso Seguro");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setResizable(false); // Bloqueo de redimensionamiento para preservar diseño
    }

    private void inicializarComponentes() {
        // [Custom UI] Panel con fondo degradado (Override de paintComponent).
        // Mejora la UX visual sin depender de imágenes externas pesadas.
        JPanel panelFondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                // Degradado lineal: Azul Oscuro (Night Blue) a Azul Acero
                GradientPaint gp = new GradientPaint(0, 0, new Color(28, 40, 51), 0, getHeight(), new Color(52, 73, 94));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelFondo.setLayout(null);

        // Branding / Título
        JLabel lblTitulo = new JLabel("EcoLogistics", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setBounds(0, 60, 400, 40);
        panelFondo.add(lblTitulo);

        JLabel lblSub = new JLabel("Tu carga, bajo control inteligente", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(200, 200, 200));
        lblSub.setBounds(0, 100, 400, 20);
        panelFondo.add(lblSub);

        // Campos de texto (Input)
        JLabel lblUser = new JLabel("USUARIO");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setBounds(50, 180, 300, 20);
        panelFondo.add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(50, 205, 300, 35);
        txtUser.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // Padding interno
        panelFondo.add(txtUser);

        JLabel lblPass = new JLabel("CONTRASEÑA");
        lblPass.setForeground(Color.WHITE);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setBounds(50, 260, 300, 20);
        panelFondo.add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(50, 285, 300, 35);
        txtPass.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        panelFondo.add(txtPass);

        // Botón de Acción (Trigger)
        btnLogin = new JButton("INGRESAR");
        btnLogin.setBounds(50, 380, 300, 45);
        btnLogin.setBackground(new Color(46, 204, 113)); // Verde Esmeralda (Action Color)
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Event listener: Click o Enter
        btnLogin.addActionListener((ActionEvent e) -> {
            loguear();
        });
        panelFondo.add(btnLogin);

        // Footer / Copyright
        JLabel lblFooter = new JLabel("© 2025 EcoLogistics Secure System", SwingConstants.CENTER);
        lblFooter.setForeground(new Color(150, 150, 150));
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblFooter.setBounds(0, 480, 400, 20);
        panelFondo.add(lblFooter);

        add(panelFondo);
    }

    /**
     * Lógica de Control de Sesión. Captura inputs y solicita autenticación al
     * Controlador. Gestiona la transición hacia el Dashboard si las
     * credenciales son válidas.
     */
    private void loguear() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword()); // Conversión segura char[] a String

        // Validación Local (Client-side validation)
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese usuario y contraseña", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UsuarioController controller = new UsuarioController();
        Usuario usuario = controller.login(user, pass); // Invocación al Backend (SQL + BCrypt)

        if (usuario != null) {
            // Verificación de estado de cuenta (Soft Delete check)
            if (!usuario.isActivo()) {
                JOptionPane.showMessageDialog(this, "Usuario inactivo. Contacte al administrador.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // [Session Start] Autenticación exitosa.
            this.dispose(); // Destruimos la ventana de login para liberar recursos y prevenir "Back".

            // Inyección de Dependencia: Pasamos el objeto Usuario al Dashboard para configurar el Proxy de roles.
            new DashboardView(usuario).setVisible(true);

        } else {
            // Feedback de seguridad genérico (Evita User Enumeration)
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos", "Error de Acceso", JOptionPane.ERROR_MESSAGE);
        }
    }
}
