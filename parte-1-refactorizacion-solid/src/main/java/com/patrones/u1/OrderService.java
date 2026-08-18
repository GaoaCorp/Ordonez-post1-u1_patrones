package com.patrones.u1;

import java.util.List;
import java.util.Objects;

/**
 * Orquesta el procesamiento de una orden delegando cada paso en un colaborador
 * especializado.
 *
 * <p>Todas sus dependencias son abstracciones inyectadas por constructor
 * ({@link PriceCalculator}, {@link OrderRepository}, {@link OrderNotifier},
 * {@link DiscountStrategy}), de modo que la clase de alto nivel no conoce
 * ninguna implementacion concreta: DIP aplicado en su forma estricta.
 */
public class OrderService {

    private final PriceCalculator priceCalculator;
    private final OrderRepository repository;
    private final OrderNotifier notifier;
    private final DiscountStrategy discountStrategy;

    /**
     * Inyeccion por constructor: las dependencias son obligatorias, inmutables
     * y explicitas en la firma.
     */
    public OrderService(PriceCalculator priceCalculator,
                        OrderRepository repository,
                        OrderNotifier notifier,
                        DiscountStrategy discountStrategy) {
        this.priceCalculator  = Objects.requireNonNull(priceCalculator, "priceCalculator es obligatorio");
        this.repository       = Objects.requireNonNull(repository, "repository es obligatorio");
        this.notifier         = Objects.requireNonNull(notifier, "notifier es obligatorio");
        this.discountStrategy = Objects.requireNonNull(discountStrategy, "discountStrategy es obligatorio");
    }

    /**
     * Procesa una orden completa: calcula, descuenta, persiste y notifica.
     *
     * @param orderId identificador de la orden
     * @param email   correo del cliente
     * @param prices  precios de las lineas de la orden
     * @return total definitivo registrado para la orden
     */
    public double processOrder(String orderId, String email, List<Double> prices) {
        double total      = this.priceCalculator.calculateTotal(prices);
        double discounted = this.discountStrategy.apply(total);
        this.repository.save(orderId, discounted);
        this.notifier.sendConfirmation(email, orderId);
        return discounted;
    }
}
