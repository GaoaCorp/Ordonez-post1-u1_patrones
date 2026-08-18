package com.patrones.u1;

import java.util.List;

/**
 * Abstraccion del calculo del total de una orden.
 *
 * <p>Existe para que {@link OrderService} dependa de un contrato y no de una
 * implementacion concreta (DIP). Permite ademas sustituir la politica de
 * calculo (impuestos por pais, exenciones) sin tocar el servicio (OCP).
 */
public interface PriceCalculator {

    /**
     * Calcula el total de la orden a partir de los precios de sus lineas.
     *
     * @param prices precios unitarios de las lineas de la orden
     * @return total resultante segun la politica de calculo implementada
     */
    double calculateTotal(List<Double> prices);
}
