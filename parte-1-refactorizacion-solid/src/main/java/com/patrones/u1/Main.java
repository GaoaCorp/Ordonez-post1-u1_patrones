package com.patrones.u1;

import java.util.List;

/**
 * Demostracion ejecutable del sistema refactorizado.
 *
 * <p>Actua como raiz de composicion: es el unico punto del programa que
 * conoce las implementaciones concretas y las ensambla. El resto del codigo
 * trabaja exclusivamente contra abstracciones.
 */
public class Main {

    private static final double IVA_COLOMBIA = 0.19;

    public static void main(String[] args) {
        OrderRepository repository = new InMemoryOrderRepository();
        OrderNotifier notifier     = new EmailNotifier();
        PriceCalculator calculator = new TaxCalculator(IVA_COLOMBIA);
        OrderReporter reporter     = new OrderReporter();

        // Cliente VIP: la estrategia de descuento se elige en la composicion,
        // no mediante condicionales dentro del servicio.
        OrderService vipService = new OrderService(
                calculator, repository, notifier, new VipDiscount());
        vipService.processOrder("ORD-001", "vip@mail.com",
                List.of(100.0, 200.0, 50.0));

        OrderService regularService = new OrderService(
                calculator, repository, notifier, new RegularDiscount());
        regularService.processOrder("ORD-002", "reg@mail.com",
                List.of(80.0, 120.0));

        // Cliente sin categoria: OCP en accion, ninguna clase existente cambio.
        OrderService standardService = new OrderService(
                calculator, repository, notifier, new NoDiscount());
        standardService.processOrder("ORD-003", "std@mail.com",
                List.of(60.0));

        reporter.print(repository.findAll());
    }
}
