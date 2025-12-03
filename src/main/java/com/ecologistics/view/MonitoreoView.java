package com.ecologistics.view;

import com.ecologistics.controller.MonitoreoController;
import com.ecologistics.model.Envio;
import com.ecologistics.patterns.observer.IObservadorTemperatura;
import com.ecologistics.patterns.observer.MonitorTemperatura;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;
import java.util.List;

/**
 * Dashboard de Monitoreo IoT (Simulación). Representa la interfaz de control en
 * tiempo real para la flota activa. Actúa como el cliente del Patrón Observer:
 * Se suscribe a eventos críticos de telemetría para actualizar la UI
 * dinámicamente sin necesidad de "polling" constante.
 */
public class MonitoreoView extends JFrame {

    private final MonitoreoController controller;

    // [Pattern: Observer - Subject] El núcleo lógico que emite las notificaciones.
    private MonitorTemperatura monitorActual;

    // Componentes UI
    private JComboBox<Envio> cmbEnviosActivos;
    private JSlider sliderTemperatura; // Simulador de hardware (Sensor Input)
    private JLabel lblValorTemp;
    private JTextArea txtLog;
    private JPanel panelEstadoVisual; // Feedback visual (Semáforo: Verde/Rojo)
    private JLabel lblRangoPermitido;

    public MonitoreoView() {
        this.controller = new MonitoreoController();
        configurarVentana();
        inicializarComponentes();
        cargarEnvios(); // Data Binding inicial
    }

    private void configurarVentana() {
        setTitle("EcoLogistics - Centro de Monitoreo IoT");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // No cerrar toda la app, solo el módulo.
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // --- PANEL SUPERIOR (Selección de Contexto) ---
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTop.setBackground(Color.WHITE);
        panelTop.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelTop.add(new JLabel("Seleccionar Envío en Ruta: "));

        cmbEnviosActivos = new JComboBox<>();
        cmbEnviosActivos.setPreferredSize(new Dimension(300, 30));

        // Custom Renderer: Para mostrar "Código - Descripción" en lugar de la referencia de memoria.
        cmbEnviosActivos.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Envio) {
                    Envio e = (Envio) value;
                    setText(e.getCodigoSeguimiento() + " - " + e.getDescripcion() + " (" + e.getTipoProducto() + ")");
                }
                return this;
            }
        });

        JButton btnConectar = new JButton("Conectar Sensor");
        btnConectar.setBackground(new Color(52, 152, 219));
        btnConectar.setForeground(Color.WHITE);

        panelTop.add(cmbEnviosActivos);
        panelTop.add(btnConectar);
        add(panelTop, BorderLayout.NORTH);

        // --- PANEL CENTRAL (Simulación de Hardware) ---
        JPanel panelCentro = new JPanel();
        panelCentro.setLayout(null);
        panelCentro.setBackground(new Color(236, 240, 241));

        // Semáforo de Estado (Visual Alert)
        panelEstadoVisual = new JPanel();
        panelEstadoVisual.setBounds(50, 30, 150, 150);
        panelEstadoVisual.setBackground(Color.GRAY);
        panelEstadoVisual.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        JLabel lblEstado = new JLabel("ESTADO", SwingConstants.CENTER);
        lblEstado.setForeground(Color.WHITE);
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panelEstadoVisual.add(lblEstado);
        panelCentro.add(panelEstadoVisual);

        // Slider de Temperatura (Input Simulado)
        JLabel lblTituloSensor = new JLabel("Simulador de Sensor Térmico (°C)");
        lblTituloSensor.setBounds(250, 30, 300, 20);
        panelCentro.add(lblTituloSensor);

        // Configuración de rango operativo simulado (-10°C a 40°C)
        sliderTemperatura = new JSlider(JSlider.HORIZONTAL, -10, 40, 20);
        sliderTemperatura.setBounds(250, 60, 400, 50);
        sliderTemperatura.setMajorTickSpacing(10);
        sliderTemperatura.setMinorTickSpacing(1);
        sliderTemperatura.setPaintTicks(true);
        sliderTemperatura.setPaintLabels(true);
        sliderTemperatura.setEnabled(false); // Bloqueado hasta que se inicie sesión con el sensor
        panelCentro.add(sliderTemperatura);

        lblValorTemp = new JLabel("Lectura Actual: -- °C");
        lblValorTemp.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblValorTemp.setBounds(250, 120, 200, 30);
        panelCentro.add(lblValorTemp);

        lblRangoPermitido = new JLabel("Rango Seguro: --");
        lblRangoPermitido.setForeground(new Color(100, 100, 100));
        lblRangoPermitido.setBounds(450, 120, 200, 30);
        panelCentro.add(lblRangoPermitido);

        add(panelCentro, BorderLayout.CENTER);

        // --- PANEL INFERIOR (Logs / Observer Output) ---
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.setBorder(BorderFactory.createTitledBorder("Bitácora de Eventos (Observer Log)"));
        panelSur.setPreferredSize(new Dimension(800, 200));

        txtLog = new JTextArea();
        txtLog.setEditable(false); // Log de solo lectura
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setBackground(new Color(30, 30, 30));
        txtLog.setForeground(Color.GREEN); // Estilo Consola/Terminal

        // Botón de Cierre de Ciclo Logístico
        JButton btnEntregar = new JButton("FINALIZAR ENTREGA (Liberar Camión)");
        btnEntregar.setBackground(new Color(243, 156, 18));

        panelSur.add(btnEntregar, BorderLayout.NORTH);

        // Acción: Liberación de recursos (Vehículo/Conductor)
        btnEntregar.addActionListener(e -> {
            Envio env = (Envio) cmbEnviosActivos.getSelectedItem();
            if (env != null) {
                controller.finalizarEnvio(env.getId());
                JOptionPane.showMessageDialog(this, "Envío finalizado. El camión ahora está libre.");
                dispose(); // Cierre del módulo para forzar refresco en próxima apertura
            }
        });

        panelSur.add(new JScrollPane(txtLog), BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);

        // --- EVENTOS ---
        btnConectar.addActionListener(e -> conectarSensor());

        // Listener de simulación: Captura el movimiento del slider como si fuera data real del sensor.
        sliderTemperatura.addChangeListener((ChangeEvent e) -> {
            if (!sliderTemperatura.getValueIsAdjusting() && monitorActual != null) {
                actualizarLectura();
            }
        });
    }

    private void cargarEnvios() {
        List<Envio> lista = controller.listarEnviosActivos();
        cmbEnviosActivos.removeAllItems();
        for (Envio env : lista) {
            cmbEnviosActivos.addItem(env);
        }
    }

    /**
     * [IoT Binding] Inicialización del Monitor. Crea la instancia del Sujeto
     * (Subject) y registra esta Vista (Observer) para recibir alertas.
     */
    private void conectarSensor() {
        Envio envioSeleccionado = (Envio) cmbEnviosActivos.getSelectedItem();
        if (envioSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un envío primero.");
            return;
        }

        // 1. Instanciación del Sujeto (Monitor de Temperatura)
        // Se le inyecta el envío para que conozca las reglas de negocio (Min/Max).
        monitorActual = new MonitorTemperatura(envioSeleccionado);

        // 2. Registro del Observador (Suscripción)
        // Utilizamos una clase anónima para implementar la reacción inmediata ante alertas.
        monitorActual.agregarObservador(new IObservadorTemperatura() {
            @Override
            public void alertaTemperatura(double temperatura, String mensaje) {
                // [Reactive UI Update] Este código se dispara AUTOMÁTICAMENTE por el patrón Observer.

                // Feedback Visual Crítico (Semáforo Rojo)
                panelEstadoVisual.setBackground(Color.RED);

                // Registro de Auditoría en Pantalla
                txtLog.append("!!! ALERTA RECIBIDA !!! " + mensaje + "\n");

                // Persistencia Automática del Incidente (Vía Controller)
                controller.registrarIncidenteBD(envioSeleccionado.getId(), temperatura);
            }
        });

        // Configuración UI post-conexión
        sliderTemperatura.setEnabled(true);

        // Calibración inicial: Posicionar el slider en un valor seguro promedio.
        int tempInicial = (int) ((envioSeleccionado.getTempMin() + envioSeleccionado.getTempMax()) / 2);
        sliderTemperatura.setValue(tempInicial);

        lblRangoPermitido.setText("Rango Seguro: " + envioSeleccionado.getTempMin() + "°C - " + envioSeleccionado.getTempMax() + "°C");
        panelEstadoVisual.setBackground(new Color(39, 174, 96)); // Verde (Sistema Nominal)

        txtLog.append(">> Sensor conectado a envío " + envioSeleccionado.getCodigoSeguimiento() + "\n");
        txtLog.append(">> Monitoreando rango: " + envioSeleccionado.getTempMin() + " a " + envioSeleccionado.getTempMax() + "\n");
    }

    /**
     * [Telemetry Ingestion] Simulación de lectura de hardware. Toma el valor
     * del slider y lo empuja al Sujeto (Monitor) para su evaluación.
     */
    private void actualizarLectura() {
        int valor = sliderTemperatura.getValue();
        lblValorTemp.setText("Lectura Actual: " + valor + " °C");

        // [Data Push] Ingesta de datos al Dominio.
        // El Monitor evaluará si este valor viola las reglas (State Pattern) y notificará si es necesario.
        monitorActual.nuevaLectura((double) valor);

        // Lógica visual simple para mantener el verde mientras estemos en rango.
        // (El rojo lo maneja el Observer callback).
        if (valor >= monitorActual.getEnvio().getTempMin() && valor <= monitorActual.getEnvio().getTempMax()) {
            panelEstadoVisual.setBackground(new Color(39, 174, 96)); // Reset a Verde
        }
    }
}
