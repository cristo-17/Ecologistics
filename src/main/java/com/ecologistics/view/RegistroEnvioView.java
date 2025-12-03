package com.ecologistics.view;

import com.ecologistics.controller.LogisticaController;
import com.ecologistics.model.Usuario;
import com.ecologistics.model.Vehiculo;
import com.ecologistics.patterns.memento.HistorialCaretaker;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vista Transaccional Principal. Gestiona el alta de nuevos envíos y la
 * consulta de rutas. Actúa como punto de convergencia de múltiples patrones de
 * diseño: 1. Memento: Para el control de versiones del campo descripción
 * (Undo). 2. Decorator: Para la composición dinámica de costos. 3.
 * Facade/Builder: Invocados a través del Controlador para la persistencia.
 */
public class RegistroEnvioView extends JDialog {

    private final Usuario usuarioLogueado;
    private final LogisticaController controller;

    // Paneles de UI
    private JPanel panelPrincipal;
    private CardLayout cardLayout; // Layout Manager para alternar entre Formulario y Lista

    // --- VISTA A: FORMULARIO ---
    private JPanel panelFormulario;
    private JComboBox<String> cmbTipoProducto;
    private JTextArea txtDescripcion;
    private JSpinner spnCantidad;
    private JComboBox<Vehiculo> cmbVehiculos;
    private JButton btnGuardar;
    private JLabel lblFotoConductor;

    // [Pattern: Decorator] Componentes para selección de servicios adicionales
    private JCheckBox chkSeguro;
    private JCheckBox chkEmpaque;
    private JLabel lblCostoTotal;

    // [Pattern: Memento] Gestión de estado de UI (Snapshots)
    private JButton btnGuardarEstado; // Trigger "Save State"
    private JButton btnDeshacer;      // Trigger "Restore State"
    private HistorialCaretaker caretaker; // El 'Guardián' del historial

    // --- VISTA B: TABLA LISTADO ---
    private JPanel panelLista;
    private JTable tablaEnvios;
    private DefaultTableModel modeloTabla;

    public RegistroEnvioView(JFrame parent, Usuario usuario) {
        super(parent, "Gestión Logística", true); // Modal Dialog
        this.usuarioLogueado = usuario;

        // [Dependency Injection] Inicialización de controladores y gestores
        this.controller = new LogisticaController();
        this.caretaker = new HistorialCaretaker();

        setSize(800, 630);
        setLocationRelativeTo(parent);
        setResizable(false);

        inicializarComponentes();

        // [UX Logic] Adaptación de la vista según el perfil del usuario (Role-Based UI)
        aplicarLogicaPorRol();
    }

    private void inicializarComponentes() {
        cardLayout = new CardLayout();
        panelPrincipal = new JPanel(cardLayout);

        construirPanelFormulario();
        construirPanelLista();

        panelPrincipal.add(panelFormulario, "FORMULARIO");
        panelPrincipal.add(panelLista, "LISTA");
        add(panelPrincipal);
    }

    private void construirPanelFormulario() {
        panelFormulario = new JPanel(null);
        panelFormulario.setBackground(new Color(236, 240, 241));

        JLabel lblTitulo = new JLabel("Registrar Nueva Carga");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(44, 62, 80));
        lblTitulo.setBounds(30, 20, 300, 30);
        panelFormulario.add(lblTitulo);

        // 1. Selector de Tipo (Trigger del Factory Method en el Controller)
        crearLabel(panelFormulario, "Tipo de Producto (Factory):", 70);
        cmbTipoProducto = new JComboBox<>(new String[]{"MEDICAMENTO", "AGRO"});
        cmbTipoProducto.setBounds(30, 95, 420, 35);
        panelFormulario.add(cmbTipoProducto);

        // 2. Descripción con soporte MEMENTO
        crearLabel(panelFormulario, "Descripción (Memento):", 140);
        txtDescripcion = new JTextArea();
        txtDescripcion.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JScrollPane scroll = new JScrollPane(txtDescripcion);
        scroll.setBounds(30, 165, 350, 80);
        panelFormulario.add(scroll);

        // Controles de Memento (Guardar / Deshacer)
        btnGuardarEstado = new JButton(" 💾 ");
        btnGuardarEstado.setToolTipText("Guardar texto actual");
        btnGuardarEstado.setBounds(390, 165, 50, 35);
        btnGuardarEstado.addActionListener(e -> {
            // [Memento Action] Crea snapshot del estado actual y lo apila
            caretaker.guardar(txtDescripcion.getText());
            JOptionPane.showMessageDialog(this, "Estado guardado en memoria.");
        });
        panelFormulario.add(btnGuardarEstado);

        btnDeshacer = new JButton(" ↩ ");
        btnDeshacer.setToolTipText("Deshacer cambios");
        btnDeshacer.setBounds(390, 210, 50, 35);
        btnDeshacer.addActionListener(e -> {
            // [Memento Action] Restaura el último snapshot disponible
            if (caretaker.puedeDeshacer()) {
                txtDescripcion.setText(caretaker.deshacer());
            } else {
                JOptionPane.showMessageDialog(this, "No hay estados anteriores.");
            }
        });
        panelFormulario.add(btnDeshacer);

        // 3. Cantidad y Decorators (Cálculo de Precios)
        crearLabel(panelFormulario, "Cantidad:", 260);
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
        spnCantidad.setBounds(30, 285, 150, 35);
        // Recálculo automático al cambiar valor
        spnCantidad.addChangeListener(e -> calcularCostoDecorator());
        panelFormulario.add(spnCantidad);

        JLabel lblExtras = new JLabel("Servicios Adicionales (Decorator):");
        lblExtras.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblExtras.setBounds(200, 260, 250, 20);
        panelFormulario.add(lblExtras);

        chkSeguro = new JCheckBox("Seguro Carga (+15%)");
        chkSeguro.setBackground(new Color(236, 240, 241));
        chkSeguro.setBounds(200, 285, 160, 20); // Ancho ajustado
        panelFormulario.add(chkSeguro);

        chkEmpaque = new JCheckBox("Empaque Térmico (+$20)");
        chkEmpaque.setBackground(new Color(236, 240, 241));
        chkEmpaque.setBounds(200, 310, 180, 20);
        panelFormulario.add(chkEmpaque);

        // Etiqueta de Resultado (Uniformidad visual)
        lblCostoTotal = new JLabel("Costo Total: $100.00 (Base)");
        lblCostoTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCostoTotal.setForeground(new Color(39, 174, 96));
        lblCostoTotal.setBounds(30, 335, 420, 50);
        panelFormulario.add(lblCostoTotal);

        // Event Listeners para recálculo dinámico (Decorator Trigger)
        java.awt.event.ActionListener actualizarPrecio = e -> calcularCostoDecorator();
        chkSeguro.addActionListener(actualizarPrecio);
        chkEmpaque.addActionListener(actualizarPrecio);

        // 4. Asignación de Recursos (DAO)
        crearLabel(panelFormulario, "Asignar Transporte (DAO):", 400);
        cmbVehiculos = new JComboBox<>();
        cmbVehiculos.setBounds(30, 425, 420, 35);
        panelFormulario.add(cmbVehiculos);

        // Visualización de Activos (Foto del Camión)
        lblFotoConductor = new JLabel();
        lblFotoConductor.setBounds(470, 240, 280, 180);
        lblFotoConductor.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblFotoConductor.setHorizontalAlignment(SwingConstants.CENTER);
        lblFotoConductor.setText("Vehículo");
        panelFormulario.add(lblFotoConductor);

        // Lógica de carga de imagen dinámica
        cmbVehiculos.addActionListener(e -> {
            Vehiculo v = (Vehiculo) cmbVehiculos.getSelectedItem();
            if (v != null && v.getRutaFoto() != null) {
                try {
                    ImageIcon icon = new ImageIcon(v.getRutaFoto());
                    if (icon.getIconWidth() > 0) {
                        Image img = icon.getImage().getScaledInstance(280, 180, Image.SCALE_SMOOTH);
                        lblFotoConductor.setIcon(new ImageIcon(img));
                        lblFotoConductor.setText("");
                    } else {
                        lblFotoConductor.setIcon(null);
                        lblFotoConductor.setText("No img");
                    }
                } catch (Exception ex) {
                    lblFotoConductor.setText("Error");
                }
            } else {
                lblFotoConductor.setIcon(null);
                lblFotoConductor.setText("Vehículo");
            }
        });

        // Botones de Acción Global
        btnGuardar = new JButton("PROCESAR DESPACHO");
        btnGuardar.setBounds(260, 530, 190, 45);
        btnGuardar.setBackground(new Color(39, 174, 96));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGuardar.addActionListener(e -> guardarEnvio());
        panelFormulario.add(btnGuardar);

        JButton btnCancelar = new JButton("CERRAR");
        btnCancelar.setBounds(30, 530, 150, 45);
        btnCancelar.setBackground(new Color(192, 57, 43));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancelar.addActionListener(e -> dispose());
        panelFormulario.add(btnCancelar);
    }

    /**
     * [Pattern: Decorator] Lógica de Composición de Costos. Envuelve el objeto
     * base de cotización con capas adicionales (Seguro, Empaque) según la
     * selección del usuario, calculando el precio final dinámicamente.
     */
    private void calcularCostoDecorator() {
        // 1. Base Calculation
        int cantidad = (int) spnCantidad.getValue();
        double precioBaseUnitario = 100.0; // Tarifa estándar fija
        double base = precioBaseUnitario * cantidad;

        // 2. Decorator Chaining (Envoltura)
        com.ecologistics.patterns.decorator.ICotizacion cotizacion = new com.ecologistics.patterns.decorator.CotizacionBase();

        if (chkSeguro.isSelected()) {
            cotizacion = new com.ecologistics.patterns.decorator.SeguroDecorator(cotizacion);
        }
        if (chkEmpaque.isSelected()) {
            // Uso de Inner Class para el Decorator de Empaque
            cotizacion = new EmpaqueDecorator(cotizacion);
        }

        // 3. Execution & Display
        double total = cotizacion.calcularCosto(base);

        // HTML Formatting para presentación limpia multilínea
        String mensaje = String.format(
                "<html>Costo Total: $%.2f<br>%s</html>",
                total,
                cotizacion.getDescripcion()
        );
        lblCostoTotal.setText(mensaje);
    }

    // --- VISTA LISTADO (Consulta) ---
    private void construirPanelLista() {
        panelLista = new JPanel(new BorderLayout());
        JPanel pnlHead = new JPanel(new BorderLayout());
        pnlHead.setBackground(new Color(44, 62, 80));
        pnlHead.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblTitulo = new JLabel("Consulta de Envíos / Rutas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        pnlHead.add(lblTitulo, BorderLayout.WEST);

        // Personalización para Conductores (Mostrar Foto y Nombre)
        if (usuarioLogueado.getRol().getNombre().equalsIgnoreCase("CONDUCTOR")) {
            String rutaFoto = controller.obtenerFotoPorUsuario(usuarioLogueado.getId());
            if (rutaFoto != null) {
                JPanel pnlInfoConductor = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                pnlInfoConductor.setOpaque(false);
                JLabel lblNombre = new JLabel(usuarioLogueado.getNombreCompleto());
                lblNombre.setForeground(Color.WHITE);
                JLabel lblFoto = new JLabel();
                lblFoto.setPreferredSize(new Dimension(90, 90));
                lblFoto.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                try {
                    ImageIcon icon = new ImageIcon(rutaFoto);
                    Image img = icon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
                    lblFoto.setIcon(new ImageIcon(img));
                } catch (Exception e) {
                }
                pnlInfoConductor.add(lblNombre);
                pnlInfoConductor.add(lblFoto);
                pnlHead.add(pnlInfoConductor, BorderLayout.EAST);
            }
        }
        panelLista.add(pnlHead, BorderLayout.NORTH);

        String[] columnas = {"Código", "Producto", "Estado", "Vehículo / Conductor", "Min °C", "Max °C"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Grid de solo lectura
            }
        };

        // Carga de datos reales desde el Controller
        List<String[]> dataReal = controller.obtenerListadoEnvios();
        for (String[] fila : dataReal) {
            modeloTabla.addRow(fila);
        }

        tablaEnvios = new JTable(modeloTabla);
        tablaEnvios.setRowHeight(30);
        panelLista.add(new JScrollPane(tablaEnvios), BorderLayout.CENTER);

        JPanel pnlSur = new JPanel();
        JButton btnCerrar = new JButton("Cerrar Vista");
        btnCerrar.addActionListener(e -> dispose());
        pnlSur.add(btnCerrar);
        panelLista.add(pnlSur, BorderLayout.SOUTH);
    }

    /**
     * [Role-Based Access Control] Adaptación de la Interfaz. Modifica el
     * comportamiento del CardLayout para mostrar la vista correspondiente al
     * Rol.
     */
    private void aplicarLogicaPorRol() {
        String rol = usuarioLogueado.getRol().getNombre().toUpperCase();
        switch (rol) {
            case "ADMIN", "OPERADOR" -> {
                // Permisos de Escritura: Se muestra el Formulario de Registro
                cargarVehiculosEnCombo();
                cardLayout.show(panelPrincipal, "FORMULARIO");
                setTitle("Registro - " + rol);
            }
            case "AUDITOR" -> {
                // Solo Lectura: Se muestra el listado general
                cardLayout.show(panelPrincipal, "LISTA");
                setTitle("Auditoría - SOLO LECTURA");
            }
            case "CONDUCTOR" -> {
                // Vista Limitada: Solo sus rutas asignadas
                cardLayout.show(panelPrincipal, "LISTA");
                setTitle("Mis Rutas - " + usuarioLogueado.getNombreCompleto());
            }
        }
    }

    private void cargarVehiculosEnCombo() {
        List<Vehiculo> flota = controller.obtenerVehiculos();
        cmbVehiculos.removeAllItems();
        for (Vehiculo v : flota) {
            cmbVehiculos.addItem(v);
        }
    }

    private void crearLabel(JPanel p, String txt, int y) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setBounds(30, y, 200, 20);
        p.add(l);
    }

    /**
     * Procesamiento del Envío (Transactional Submit). Coordina validaciones de
     * negocio y delega la creación al Controller (Facade/Builder).
     */
    private void guardarEnvio() {
        try {
            // Inputs
            String tipo = (String) cmbTipoProducto.getSelectedItem();
            String desc = txtDescripcion.getText();
            int cant = (int) spnCantidad.getValue();
            Vehiculo vehiculo = (Vehiculo) cmbVehiculos.getSelectedItem();

            if (desc.isEmpty() || vehiculo == null) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos");
                return;
            }

            // [Business Rule] Validación de Integridad de Recursos.
            // Previene la asignación de vehículos que se encuentran actualmente en ruta activa (Concurrency Check).
            String conductorOcupado = controller.validarDisponibilidad(vehiculo.getId());
            if (conductorOcupado != null) {
                JOptionPane.showMessageDialog(this,
                        "CAMIÓN OCUPADO\nResponsable actual: " + conductorOcupado
                        + "\nDebe finalizar el viaje anterior en Monitoreo.",
                        "Error de Disponibilidad", JOptionPane.WARNING_MESSAGE);
                return; // Abortar operación: Resource Locked.
            }

            // Delegación al Controlador: Orquesta Factory, Builder y Facade.
            controller.procesarCreacionEnvio(tipo, desc, cant, vehiculo, usuarioLogueado.getId());

            JOptionPane.showMessageDialog(this, "¡Envío Registrado! Bloque Génesis creado.");
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Concrete Decorator (Inner Class). Implementación local del servicio de
     * Empaque para uso exclusivo de esta vista.
     */
    class EmpaqueDecorator extends com.ecologistics.patterns.decorator.DecoradorCotizacion {

        public EmpaqueDecorator(com.ecologistics.patterns.decorator.ICotizacion c) {
            super(c);
        }

        @Override
        public double calcularCosto(double p) {
            return super.calcularCosto(p) + 20.0; // Tarifa plana
        }

        @Override
        public String getDescripcion() {
            return super.getDescripcion() + " + Empaque";
        }
    }
}
