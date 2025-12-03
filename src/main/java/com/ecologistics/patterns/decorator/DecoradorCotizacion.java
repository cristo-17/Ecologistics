package com.ecologistics.patterns.decorator;

/**
 * Base Abstracta del Patrón Decorator. Implementa la estructura fundamental de
 * "Wrapping" (Envoltura). Mantiene una referencia al siguiente componente en la
 * cadena de decoración, permitiendo añadir comportamientos dinámicamente sin
 * modificar la clase original.
 */
public abstract class DecoradorCotizacion implements ICotizacion {

    // Referencia al objeto envuelto (Componente o Decorador previo).
    // 'protected' para permitir acceso directo desde las implementaciones concretas (Seguro, Empaque).
    protected ICotizacion cotizacionDecorada;

    // Inyección de dependencia obligatoria: Un decorador no puede existir sin algo que decorar.
    public DecoradorCotizacion(ICotizacion cotizacion) {
        this.cotizacionDecorada = cotizacion;
    }

    /**
     * Delegación de Responsabilidad. Por defecto, reenvía la llamada al objeto
     * envuelto. Las subclases (Decoradores Concretos) sobreescribirán este
     * método para inyectar su lógica (Suma de costos).
     */
    @Override
    public double calcularCosto(double precioBase) {
        return cotizacionDecorada.calcularCosto(precioBase);
    }

    @Override
    public String getDescripcion() {
        return cotizacionDecorada.getDescripcion();
    }
}
