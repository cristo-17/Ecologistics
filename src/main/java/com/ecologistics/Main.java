package com.ecologistics;

import com.ecologistics.view.LoginView;
import javax.swing.JOptionPane;

public class Main {

    public static void main(String[] args) {
        // UX: Forzar 'Nimbus' para consistencia visual cross-platform (Windows/Linux/Mac).
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { // Nimbus se ve moderno y limpio
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // Fallback: Si falla Nimbus, usar default del OS. No bloqueante.
            System.err.println("No se pudo cargar el tema visual.");
        }

        // Threading: Swing no es thread-safe. Inicialización obligatoria en el EDT (Event Dispatch Thread).
        java.awt.EventQueue.invokeLater(() -> {
            try {
                System.out.println(">>> Iniciando EcoLogistics System v1.0");
                new LoginView().setVisible(true);
            } catch (Exception e) {
                // Fault Tolerance: Captura global de errores de arranque para evitar crash silencioso.
                JOptionPane.showMessageDialog(null, "Error crítico al iniciar: " + e.getMessage());
                e.printStackTrace();
            }
        });

    }
}
