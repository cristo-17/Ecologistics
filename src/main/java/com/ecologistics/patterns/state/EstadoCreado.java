package com.ecologistics.patterns.state;

import com.ecologistics.model.Envio;

/**
 * Estado Inicial: CREADO. Representa un envío que ha sido registrado
 * administrativamente pero aún se encuentra en almacén. Restringe operaciones
 * que solo tienen sentido durante el transporte activo.
 */
public class EstadoCreado implements EstadoEnvio {

    @Override
    public void iniciarTransporte(Envio envio) {
        System.out.println(">> [State] El camión ha salido del almacén.");
        // Actualización de estado en memoria. La persistencia ocurrirá en el siguiente ciclo del Controller.
        envio.setEstado("EN_RUTA");
    }

    @Override
    public void reportarIncidente(Envio envio, String detalle) {
        // [Logic Constraint] No se pueden generar alertas de ruta si el vehículo no ha partido.
        System.out.println(">> [State] Error: No se pueden reportar incidentes de ruta en almacén.");
    }

    @Override
    public void finalizarEntrega(Envio envio) {
        // Validación de flujo: No se puede entregar algo que no ha salido.
        System.out.println(">> [State] Error: No se puede finalizar un envío que no ha salido.");
    }

    @Override
    public String getNombreEstado() {
        return "CREADO";
    }
}
