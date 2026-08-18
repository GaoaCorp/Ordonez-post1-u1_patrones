package com.patrones.u1.legacy;

import java.util.ArrayList;
import java.util.List;

/**
 * Version original del God Object, conservada como linea base del ejercicio.
 *
 * <p>No forma parte del flujo de ejecucion: se mantiene en el paquete
 * {@code legacy} para que el lector pueda contrastar el punto de partida con
 * el diseno refactorizado descrito en el README. Concentra cinco
 * responsabilidades (calculo, descuento, persistencia, notificacion y
 * reporte) y por eso viola SRP, OCP y DIP de forma simultanea.
 *
 * @deprecated sustituida por {@link com.patrones.u1.OrderService} y sus
 *             colaboradores especializados.
 */
@Deprecated
public class OrderProcessor {

    private final List<String> orders = new ArrayList<>();
    private final double taxRate = 0.19;

    // Responsabilidad 1: logica de negocio
    public double calculateTotal(List<Double> prices) {
        double subtotal = 0;
        for (double p : prices) {
            subtotal += p;
        }
        return subtotal + (subtotal * this.taxRate);
    }

    // Responsabilidad 2: descuentos (segundo algoritmo en la misma clase)
    public double applyDiscount(double total, String customerType) {
        if ("VIP".equals(customerType)) {
            return total * 0.85;
        }
        if ("REGULAR".equals(customerType)) {
            return total * 0.95;
        }
        return total;
    }

    // Responsabilidad 3: persistencia
    public void saveOrder(String orderId, double total) {
        this.orders.add(orderId + ":" + total);
        System.out.println("[DB] Orden guardada: " + orderId);
    }

    // Responsabilidad 4: notificacion
    public void sendEmail(String email, String orderId) {
        System.out.println("[EMAIL] Enviando a " + email
                + " confirmacion de orden " + orderId);
    }

    // Responsabilidad 5: reporte / presentacion
    public void printReport() {
        System.out.println("=== Reporte de Ordenes ===");
        for (String o : this.orders) {
            System.out.println("  " + o);
        }
    }
}
