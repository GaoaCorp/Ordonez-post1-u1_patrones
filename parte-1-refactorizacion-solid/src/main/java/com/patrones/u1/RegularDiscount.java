package com.patrones.u1;

/** Descuento del 5% aplicado a clientes con categoria REGULAR. */
public class RegularDiscount implements DiscountStrategy {

    private static final double DISCOUNT_FACTOR = 0.95;

    @Override
    public double apply(double total) {
        return total * DISCOUNT_FACTOR;
    }
}
