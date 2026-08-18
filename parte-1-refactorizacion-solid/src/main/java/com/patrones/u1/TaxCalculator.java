package com.patrones.u1;

import java.util.List;

/**
 * Calcula el total de una orden aplicando una tasa de impuesto fija.
 *
 * <p>Unica responsabilidad: aritmetica de impuestos (SRP). No conoce
 * persistencia, notificacion ni presentacion.
 */
public class TaxCalculator implements PriceCalculator {

    private final double taxRate;

    /**
     * @param taxRate tasa de impuesto expresada en tanto por uno (0.19 = 19%)
     */
    public TaxCalculator(double taxRate) {
        if (taxRate < 0) {
            throw new IllegalArgumentException("La tasa de impuesto no puede ser negativa");
        }
        this.taxRate = taxRate;
    }

    @Override
    public double calculateTotal(List<Double> prices) {
        double subtotal = prices.stream().mapToDouble(Double::doubleValue).sum();
        return subtotal + (subtotal * this.taxRate);
    }
}
