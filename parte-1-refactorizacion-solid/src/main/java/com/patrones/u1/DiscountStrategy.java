package com.patrones.u1;

/**
 * Estrategia de descuento aplicable al total de una orden.
 *
 * <p>Corazon de la correccion de OCP: agregar un nuevo tipo de cliente
 * significa agregar una implementacion nueva de esta interfaz, nunca
 * modificar una clase existente.
 */
public interface DiscountStrategy {

    /**
     * @param total total de la orden antes del descuento
     * @return total despues de aplicar la politica de descuento
     */
    double apply(double total);
}
