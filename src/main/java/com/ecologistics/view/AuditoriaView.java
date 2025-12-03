package com.ecologistics.view;

import com.ecologistics.controller.BlockchainController;
import com.ecologistics.model.Bloque;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Vista de Auditoría y Forense Digital. Proporciona una interfaz gráfica para
 * la inspección del Ledger Blockchain. Implementa lógica de renderizado
 * condicional para resaltar visualmente (en rojo) aquellos bloques cuya
 * integridad criptográfica ha sido comprometida.
 */
public class AuditoriaView extends JFrame {

    private final BlockchainController controller;
    private JTable tablaBloques;
    private DefaultTableModel modeloTabla;

    // Lista de IDs marcados como "Corruptos" tras la validación de hashes.
    // Se usa para el renderizado condicional de las celdas.
    private List<Integer> idsCorruptos = new ArrayList<>();

    public AuditoriaView() {
        this.controller = new BlockchainController();
        configurarVentana();
        inicializarComponentes();
        cargarDatos();
    }

    private void configurarVentana() {
        setTitle("EcoLogistics - Auditoría Blockchain (Ledger Inmutable)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // HEADER
        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelHeader.setBackground(new Color(44, 62, 80));
        JLabel lblTitulo = new JLabel("Ledger de Trazabilidad");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);
        panelHeader.add(lblTitulo);
        add(panelHeader, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {"ID", "Fecha", "Data (JSON)", "Hash (SHA-256)", "Prev Hash"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaBloques = new JTable(modeloTabla);
        tablaBloques.setRowHeight(30);

        // [UX Enhancement] Renderizador de Celdas Personalizado.
        // Intercepta el dibujado de la tabla para inyectar lógica visual de alerta.
        tablaBloques.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                int idBloque = (int) table.getValueAt(row, 0); // Key identification

                // Si el ID está en la lista negra (Tampered), pintamos la fila de ROJO ALERTA.
                if (idsCorruptos.contains(idBloque)) {
                    c.setBackground(new Color(231, 76, 60));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
        add(new JScrollPane(tablaBloques), BorderLayout.CENTER);

        // FOOTER (Panel de Control)
        JPanel panelSur = new JPanel();

        JButton btnVerificar = new JButton("VERIFICAR INTEGRIDAD");
        btnVerificar.setBackground(new Color(39, 174, 96));
        btnVerificar.setForeground(Color.WHITE);

        // Botón "Red Team" (Simulación de Ataque).
        // Permite demostrar la resiliencia del sistema corrompiendo datos intencionalmente.
        JButton btnHack = new JButton("Simular Ataque (Tampering)");
        btnHack.setBackground(Color.BLACK);
        btnHack.setForeground(Color.RED);

        panelSur.add(btnVerificar);
        panelSur.add(btnHack);
        add(panelSur, BorderLayout.SOUTH);

        // --- ACCIONES ---
        // 1. Trigger de Validación Masiva
        btnVerificar.addActionListener(e -> {
            // Delega al controlador el recálculo costoso de hashes.
            idsCorruptos = controller.validarIntegridadCadena();
            cargarDatos(); // Refresca la UI para aplicar el renderizado rojo si es necesario.

            if (idsCorruptos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Integridad Verificada: La cadena es válida al 100%.");
            } else {
                JOptionPane.showMessageDialog(this, "ALERTA: Se detectaron " + idsCorruptos.size() + " bloques alterados.", "Data Corrupta", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 2. Inyección de Fallo (Demo)
        btnHack.addActionListener(e -> {
            if (tablaBloques.getRowCount() > 0) {
                // Atacamos el último bloque para visualización inmediata
                int ultimoId = (int) tablaBloques.getValueAt(tablaBloques.getRowCount() - 1, 0);
                controller.simularAtaqueTampering(ultimoId);

                JOptionPane.showMessageDialog(this, "Inyección SQL ejecutada: Datos del bloque " + ultimoId + " alterados.");
                cargarDatos(); // Mostramos el dato cambiado (el hash ya no coincidirá)
            }
        });
    }

    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Bloque> bloques = controller.listarBloques();
        for (Bloque b : bloques) {
            Object[] fila = {
                b.getIndex(),
                b.getTimestamp(),
                b.getData(),
                b.getHash(),
                b.getPreviousHash()
            };
            modeloTabla.addRow(fila);
        }
    }
}
