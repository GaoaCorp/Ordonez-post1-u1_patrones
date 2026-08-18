package com.patrones.u1;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Implementacion de {@link OrderRepository} respaldada por una lista en memoria.
 *
 * <p>Sustituye la responsabilidad de persistencia que el God Object tenia
 * embebida. Cambiar a una base de datos real implica crear otra implementacion
 * de la interfaz, sin tocar {@link OrderService}.
 */
public class InMemoryOrderRepository implements OrderRepository {

    private final List<String> orders = new ArrayList<>();

    @Override
    public void save(String orderId, double total) {
        this.orders.add(String.format(Locale.US, "%s:%.2f", orderId, total));
        System.out.println("[DB] Orden guardada: " + orderId);
    }

    @Override
    public List<String> findAll() {
        return List.copyOf(this.orders);
    }
}
