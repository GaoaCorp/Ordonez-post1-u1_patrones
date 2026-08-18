package com.patrones.u1;

/** Descuento del 15% aplicado a clientes con categoria VIP. */
public class VipDiscount implements DiscountStrategy {

    private static final double DISCOUNT_FACTOR = 0.85;

    @Override
    public double apply(double total) {
        return total * DISCOUNT_FACTOR;
    }
}
