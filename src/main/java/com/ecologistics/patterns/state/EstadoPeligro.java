package com.ecologistics.patterns.state;

import com.ecologistics.model.Envio;

/**
 * Estado de Excepción: PELIGRO. Se alcanza cuando se violan las reglas de
 * negocio (Cadena de Frío). Modifica el comportamiento estándar: se registran
 * auditorías adicionales y se alerta sobre la calidad al entregar.
 */
public class EstadoPeligro implements EstadoEnvio {

    @Override
    public void iniciarTransporte(Envio envio) {
        // Bloqueo operativo: Un envío comprometido no debería reiniciarse sin inspección.
        System.out.println(">> [State] Bloqueado: El envío está comprometido.");
    }

    @Override
    public void reportarIncidente(Envio envio, String detalle) {
        // Acumulación de evidencia en el log.
        System.out.println(">> [State] Se agrega más información al incidente: " + detalle);
    }

    @Override
    public void finalizarEntrega(Envio envio) {
        // [Risk Management] Se permite la entrega (para liberar el camión) pero con advertencia de calidad.
        System.out.println(">> [State] ADVERTENCIA: Entregando producto con cadena de frío rota.");
        envio.setEstado("ENTREGADO");
    }

    @Override
    public String getNombreEstado() {
        return "PELIGRO";
    }
}
