package com.ecologistics.patterns.state;

import com.ecologistics.model.Envio;

/**
 * State Interface. Define el contrato de comportamiento para el ciclo de vida
 * del envío. Permite que el objeto 'Envio' (o su monitor) cambie su
 * comportamiento en tiempo de ejecución dependiendo de su estado interno, sin
 * acoplar la lógica de transición en el cliente.
 */
public interface EstadoEnvio {

    // Transición: De CREADO -> EN_RUTA
    void iniciarTransporte(Envio envio);

    // Transición: De EN_RUTA -> PELIGRO (Triggered by Observer)
    void reportarIncidente(Envio envio, String detalle);

    // Transición: De EN_RUTA/PELIGRO -> ENTREGADO
    void finalizarEntrega(Envio envio);

    // Metadato para persistencia en BD (String mapping)
    String getNombreEstado();
}
