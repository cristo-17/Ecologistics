package com.ecologistics.patterns.observer;

import com.ecologistics.model.Envio;
import com.ecologistics.patterns.state.EstadoCreado;
import com.ecologistics.patterns.state.EstadoEnTransito;
import com.ecologistics.patterns.state.EstadoEnvio;
import com.ecologistics.patterns.state.EstadoPeligro;
import java.util.ArrayList;
import java.util.List;

/**
 * Subject (Observable) del Patrón Observer. Actúa como el núcleo del monitoreo
 * IoT. Mantiene el estado del envío y la lista de suscriptores. * [Integration
 * Note] Esta clase integra dos patrones de comportamiento: 1. Observer: Para
 * notificar a la capa de vista (UI) sobre cambios. 2. State: Para gestionar la
 * transición lógica del envío (Safe -> Danger) internamente.
 */
public class MonitorTemperatura {

    // Lista de suscriptores (UI components, loggers)
    private List<IObservadorTemperatura> observadores = new ArrayList<>();

    private Envio envioMonitoreado;

    // [Pattern: State] Referencia al comportamiento actual del envío.
    private EstadoEnvio estadoLogico;

    public MonitorTemperatura(Envio envio) {
        this.envioMonitoreado = envio;

        // Inicialización del Estado Lógico basado en la persistencia.
        // Permite reanudar el monitoreo coherente con la BD.
        if ("IN_TRANSIT".equals(envio.getEstado())) {
            this.estadoLogico = new EstadoEnTransito();
        } else {
            this.estadoLogico = new EstadoCreado(); // Default startup state
        }
    }

    public void agregarObservador(IObservadorTemperatura o) {
        observadores.add(o);
    }

    /**
     * Ingesta de datos de telemetría (Simulación de Sensor).
     *
     * @param temperaturaActual Lectura en tiempo real (Celsius).
     */
    public void nuevaLectura(double temperaturaActual) {
        // 1. [Business Rule Validation] Verificación de umbrales de Cadena de Frío.
        if (temperaturaActual > envioMonitoreado.getTempMax() || temperaturaActual < envioMonitoreado.getTempMin()) {

            String msg = "ALERTA CRÍTICA: T° " + temperaturaActual + "°C fuera de rango ("
                    + envioMonitoreado.getTempMin() + "-" + envioMonitoreado.getTempMax() + ")";

            // 2. [Pattern: State Transition] Delegación de comportamiento.
            // El estado actual procesa el incidente y decide si transiciona a 'PELIGRO'.
            estadoLogico.reportarIncidente(envioMonitoreado, msg);

            // Actualización de la referencia de estado para reflejar el compromiso de la carga.
            this.estadoLogico = new EstadoPeligro();

            // 3. [Pattern: Observer Notification] Difusión del evento a la UI.
            notificar(temperaturaActual, msg);
        }
    }

    private void notificar(double t, String msg) {
        for (IObservadorTemperatura o : observadores) {
            o.alertaTemperatura(t, msg);
        }
    }

    public Envio getEnvio() {
        return envioMonitoreado;
    }
}
