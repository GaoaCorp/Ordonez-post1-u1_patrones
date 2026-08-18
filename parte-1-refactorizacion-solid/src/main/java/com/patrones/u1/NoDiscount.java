package com.patrones.u1;

/**
 * Estrategia neutra para clientes sin categoria de descuento.
 *
 * <p>Evita que {@link OrderService} tenga que comprobar {@code null} y
 * mantiene el flujo libre de condicionales (Null Object aplicado sobre
 * la jerarquia de {@link DiscountStrategy}).
 */
public class NoDiscount implements DiscountStrategy {

    @Override
    public double apply(double total) {
        return total;
    }
}
