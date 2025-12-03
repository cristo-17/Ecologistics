package com.ecologistics.patterns.observer;

/**
 * Observer Interface (Subscriber). Define el contrato de suscripción para
 * recibir notificaciones asíncronas de telemetría. Implementa el mecanismo de
 * "Push Notification": El sujeto invoca este método cuando ocurre un evento
 * crítico.
 */
public interface IObservadorTemperatura {

    /**
     * Callback de Alerta.
     *
     * @param temperatura Valor reportado por el sensor en el momento del
     * incidente.
     * @param mensaje Detalle contextual generado por el patrón State (ej:
     * "Ruptura de Cadena de Frío").
     */
    void alertaTemperatura(double temperatura, String mensaje);
}
