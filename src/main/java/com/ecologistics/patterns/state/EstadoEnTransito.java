package com.ecologistics.patterns.state;

import com.ecologistics.model.Envio;

/**
 * Estado Activo: EN_RUTA. El envío se encuentra en movimiento. Este es el
 * estado crítico donde el monitor IoT (Observer) está activo. Permite
 * transiciones hacia 'PELIGRO' (si falla la temperatura) o 'ENTREGADO' (si
 * llega bien).
 */
public class EstadoEnTransito implements EstadoEnvio {

    @Override
    public void iniciarTransporte(Envio envio) {
        // Idempotencia: Si ya está en ruta, no hacemos nada.
        System.out.println(">> [State] El envío ya está en ruta.");
    }

    @Override
    public void reportarIncidente(Envio envio, String detalle) {
        System.out.println(">> [State] ¡INCIDENTE DETECTADO! " + detalle);
        // Transición crítica: Degradación de estado por ruptura de reglas de negocio.
        envio.setEstado("PELIGRO");
    }

    @Override
    public void finalizarEntrega(Envio envio) {
        System.out.println(">> [State] Entrega confirmada en destino.");
        // Cierre exitoso del ciclo logístico.
        envio.setEstado("ENTREGADO");
    }

    @Override
    public String getNombreEstado() {
        return "EN_RUTA";
    }
}
