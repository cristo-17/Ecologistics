package com.ecologistics.view;

import com.ecologistics.model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Vista Principal (Main Hub). Actúa como el contenedor central de la aplicación
 * y punto de navegación. Implementa el patrón PROXY (Protección) a nivel de
 * interfaz: filtra y oculta opciones de menú basándose en el Rol del usuario
 * autenticado.
 */
public class DashboardView extends JFrame {

    // Contexto de sesión: Mantiene la referencia al usuario logueado para validar permisos.
    private final Usuario usuarioLogueado;

    // Paneles principales de la estructura BorderLayout
    private JPanel panelMenu;
    private JPanel panelHeader;
    private JPanel panelContenido;

    // Referencias a botones para manipulación programática (Enable/Disable/Hide)
    private JButton btnEnvios;
    private JButton btnMonitoreo;
    private JButton btnBlockchain;
    private JButton btnUsuarios;
    private JButton btnSalir;

    public DashboardView(Usuario usuario) {
        this.usuarioLogueado = usuario;
        configurarVentana();
        inicializarComponentes();

        // [Pattern: Proxy] Ejecución de la lógica de control de acceso.
        // Se llama al final del constructor para ajustar la UI antes de mostrarla.
        aplicarSeguridadPorRol();
    }

    private void configurarVentana() {
        setTitle("EcoLogistics - Sistema de Gestión Logística");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // 1. MENU LATERAL (Sidebar)
        panelMenu = new JPanel();
        panelMenu.setBackground(new Color(33, 47, 61)); // Corporate Palette: Dark Blue
        panelMenu.setPreferredSize(new Dimension(240, 700));
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));

        // Branding
        JLabel lblLogo = new JLabel("ECO LOGISTICS");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Layout Spacing
        panelMenu.add(Box.createRigidArea(new Dimension(0, 30)));
        panelMenu.add(lblLogo);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 50)));

        // Inicialización de componentes de navegación
        btnEnvios = crearBotonMenu("Gestión de Envíos");
        btnMonitoreo = crearBotonMenu("Monitoreo en Vivo");
        btnBlockchain = crearBotonMenu("Auditoría Blockchain");
        btnUsuarios = crearBotonMenu("Gestión Usuarios");
        btnSalir = crearBotonMenu("Cerrar Sesión");

        // UX: Diferenciación visual para acciones destructivas/salida
        btnSalir.setBackground(new Color(192, 57, 43));

        // Composición del Menú
        panelMenu.add(btnEnvios);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 10)));
        panelMenu.add(btnMonitoreo);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 10)));
        panelMenu.add(btnBlockchain);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 10)));
        panelMenu.add(btnUsuarios);

        // Push to bottom: Empujar botón salir al final del panel
        panelMenu.add(Box.createVerticalGlue());
        panelMenu.add(btnSalir);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 20)));

        add(panelMenu, BorderLayout.WEST);

        // 2. HEADER (Barra de Estado Superior)
        panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);
        panelHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        panelHeader.setPreferredSize(new Dimension(getWidth(), 60));

        JLabel lblBienvenida = new JLabel("  Bienvenido, " + usuarioLogueado.getNombreCompleto());
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBienvenida.setForeground(new Color(44, 62, 80));

        JLabel lblRol = new JLabel("Rol: " + usuarioLogueado.getRol().getNombre() + "  ");
        lblRol.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblRol.setForeground(Color.GRAY);

        panelHeader.add(lblBienvenida, BorderLayout.WEST);
        panelHeader.add(lblRol, BorderLayout.EAST);
        add(panelHeader, BorderLayout.NORTH);

        // 3. CONTENIDO (Workspace Placeholder)
        panelContenido = new JPanel();
        panelContenido.setBackground(new Color(236, 240, 241));
        panelContenido.setLayout(new BorderLayout());

        JLabel lblInicio = new JLabel("Seleccione una opción del menú para comenzar", SwingConstants.CENTER);
        lblInicio.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblInicio.setForeground(Color.GRAY);
        panelContenido.add(lblInicio, BorderLayout.CENTER);
        add(panelContenido, BorderLayout.CENTER);

        // --- EVENT HANDLING ---
        btnSalir.addActionListener(e -> cerrarSesion());

        // Navegación: Instanciación de Vistas bajo demanda (Lazy Loading)
        btnEnvios.addActionListener(e -> {
            // Inyección de dependencias: Se pasa el usuario al formulario de registro
            RegistroEnvioView ventanaRegistro = new RegistroEnvioView(this, usuarioLogueado);
            ventanaRegistro.setVisible(true);
        });

        btnMonitoreo.addActionListener(e -> {
            new MonitoreoView().setVisible(true);
        });

        btnBlockchain.addActionListener(e -> {
            new AuditoriaView().setVisible(true);
        });

        btnUsuarios.addActionListener(e -> {
            new GestionUsuariosView().setVisible(true);
        });
    }

    // Factory Method Helper para estandarización de botones UI
    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(200, 40));
        btn.setBackground(new Color(44, 62, 80));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Interactive Feedback: Efecto Hover
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!btn.getText().equals("Cerrar Sesión")) {
                    btn.setBackground(new Color(52, 73, 94));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!btn.getText().equals("Cerrar Sesión")) {
                    btn.setBackground(new Color(44, 62, 80));
                }
            }
        });
        return btn;
    }

    private void cerrarSesion() {
        this.dispose(); // Destrucción del contexto actual
        new LoginView().setVisible(true); // Retorno al punto de entrada
    }

    /**
     * [CORE SECURITY] Implementación del Proxy Visual. Evalúa el Rol del
     * usuario logueado y modifica la visibilidad de los componentes. Garantiza
     * que los usuarios no puedan acceder a funcionalidades fuera de su alcance
     * simplemente ocultando los puntos de entrada (Security through UI
     * restriction).
     */
    private void aplicarSeguridadPorRol() {
        String rol = usuarioLogueado.getRol().getNombre().toUpperCase();

        switch (rol) {
            case "ADMIN":
                // Acceso Total (Root privileges): No se oculta nada.
                break;

            case "OPERADOR":
                // Perfil Operativo: Solo gestión diaria.
                // Restricción: No puede administrar usuarios ni ver la auditoría técnica.
                btnUsuarios.setVisible(false);
                btnBlockchain.setVisible(false);
                break;

            case "AUDITOR":
                // Perfil de Control: Solo lectura y verificación.
                // Restricción: No tiene permisos de escritura en usuarios.
                btnUsuarios.setVisible(false);
                break;

            case "CONDUCTOR":
                // Perfil Limitado: Solo visualización de rutas propias.
                // Restricción masiva de módulos administrativos.
                btnUsuarios.setVisible(false);
                btnBlockchain.setVisible(false);
                btnMonitoreo.setVisible(false);
                btnEnvios.setText("Mis Rutas Asignadas"); // Contextualización de la UI
                break;
        }
    }
}
