package com.ecologistics.view;

import com.ecologistics.controller.UsuarioController;
import com.ecologistics.model.Rol;
import com.ecologistics.model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista Administrativa para Gestión de Usuarios (CRUD). Interfaz gráfica
 * exclusiva para el rol 'ADMIN'. Permite el aprovisionamiento de cuentas y la
 * gestión del ciclo de vida (Activación/Desactivación) de los usuarios. Sigue
 * el patrón MVC: Delega toda la lógica de negocio y persistencia al
 * 'UsuarioController'.
 */
public class GestionUsuariosView extends JFrame {

    private final UsuarioController controller;
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;

    // Componentes del Formulario de Registro
    private JTextField txtNombre;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<Rol> cmbRoles;

    public GestionUsuariosView() {
        // [Dependency Injection] Instanciación del controlador que manejará las acciones.
        this.controller = new UsuarioController();
        configurarVentana();
        inicializarComponentes();
        cargarDatos(); // Data Binding inicial al abrir la ventana.
    }

    private void configurarVentana() {
        setTitle("EcoLogistics - Gestión de Usuarios (Admin)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // --- PANEL IZQUIERDO (Formulario de Input) ---
        JPanel panelForm = new JPanel();
        panelForm.setPreferredSize(new Dimension(300, 600));
        panelForm.setBackground(new Color(236, 240, 241));
        panelForm.setLayout(null);
        panelForm.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));

        JLabel lblTitulo = new JLabel("Nuevo Usuario");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setBounds(20, 20, 200, 30);
        panelForm.add(lblTitulo);

        // Campos de Texto
        agregarCampo(panelForm, "Nombre Completo:", 70, txtNombre = new JTextField());
        agregarCampo(panelForm, "Usuario (Login):", 140, txtUsername = new JTextField());
        // JPasswordField para enmascarar la entrada visualmente (UX Standard).
        agregarCampo(panelForm, "Contraseña:", 210, txtPassword = new JPasswordField());

        JLabel lblRol = new JLabel("Rol / Permisos:");
        lblRol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRol.setBounds(20, 280, 200, 20);
        panelForm.add(lblRol);

        cmbRoles = new JComboBox<>();
        cmbRoles.setBounds(20, 305, 250, 30);
        panelForm.add(cmbRoles);
        cargarRoles(); // Populate del Combo con datos de BD

        // Botón de Acción Principal (Create)
        JButton btnGuardar = new JButton("CREAR USUARIO");
        btnGuardar.setBounds(20, 360, 250, 40);
        btnGuardar.setBackground(new Color(41, 128, 185));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(e -> guardarUsuario());
        panelForm.add(btnGuardar);

        add(panelForm, BorderLayout.WEST);

        // --- PANEL CENTRAL (Visualización de Datos / Grid) ---
        JPanel panelTabla = new JPanel(new BorderLayout());
        String[] columnas = {"ID", "Nombre", "Usuario", "Rol", "Estado"};

        // Modelo de tabla inmutable para evitar edición directa en celdas (Read-Only View).
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setRowHeight(25);
        panelTabla.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        // Panel de Botones de Acción sobre la Tabla
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEstado = new JButton("Activar/Desactivar");
        btnEstado.setBackground(new Color(230, 126, 34));
        btnEstado.setForeground(Color.WHITE);

        // Acción de cambio de estado (Soft Delete Toggle)
        btnEstado.addActionListener(e -> cambiarEstado());

        panelBotones.add(btnEstado);
        panelTabla.add(panelBotones, BorderLayout.SOUTH);

        add(panelTabla, BorderLayout.CENTER);
    }

    // Helper para reducir boilerplate en la creación de campos UI
    private void agregarCampo(JPanel p, String label, int y, JComponent campo) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setBounds(20, y, 200, 20);
        p.add(lbl);
        campo.setBounds(20, y + 25, 250, 30);
        p.add(campo);
    }

    // Data Binding: Carga el catálogo de Roles desde el Controller al ComboBox
    private void cargarRoles() {
        List<Rol> roles = controller.listarRoles();
        for (Rol r : roles) {
            cmbRoles.addItem(r);
        }
    }

    // Data Binding: Refresca la JTable con la lista actualizada de usuarios
    private void cargarDatos() {
        modeloTabla.setRowCount(0); // Limpieza de vista previa
        List<Usuario> usuarios = controller.listarUsuarios();
        for (Usuario u : usuarios) {
            Object[] fila = {
                u.getId(),
                u.getNombreCompleto(),
                u.getUsername(),
                u.getRol().getNombre(),
                u.isActivo() ? "ACTIVO" : "INACTIVO" // Transformación visual del boolean
            };
            modeloTabla.addRow(fila);
        }
    }

    // Lógica de Captura: Valida inputs y delega la creación al Controller
    private void guardarUsuario() {
        String nombre = txtNombre.getText();
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());
        Rol rol = (Rol) cmbRoles.getSelectedItem();

        // Input Validation Básica
        if (nombre.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios");
            return;
        }

        // Invocación al Backend
        if (controller.crearUsuario(nombre, user, pass, rol)) {
            JOptionPane.showMessageDialog(this, "Usuario creado exitosamente");
            // Reset de formulario
            txtNombre.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
            cargarDatos(); // Refresh automático de la tabla
        } else {
            JOptionPane.showMessageDialog(this, "Error al crear usuario. Es posible que el username ya exista.");
        }
    }

    // Lógica de Actualización: Gestiona el cambio de estado (Activo <-> Inactivo)
    private void cambiarEstado() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla");
            return;
        }

        int id = (int) tablaUsuarios.getValueAt(fila, 0);
        String estadoActual = (String) tablaUsuarios.getValueAt(fila, 4);

        // Inversión lógica del estado
        boolean nuevoEstado = !estadoActual.equals("ACTIVO");

        if (controller.cambiarEstadoUsuario(id, nuevoEstado)) {
            cargarDatos(); // Reflejar cambio en UI
        }
    }
}
