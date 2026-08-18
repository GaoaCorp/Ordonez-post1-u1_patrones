package com.patrones.u1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del servicio refactorizado.
 *
 * <p>El hecho de que estas pruebas puedan escribirse sin base de datos ni
 * servidor de correo es la evidencia practica de que DIP quedo aplicado: el
 * servicio acepta dobles de prueba porque depende de interfaces.
 */
class OrderServiceTest {

    private static final double DELTA = 0.001;

    /** Doble de prueba que registra las ordenes sin efectos externos. */
    private static class FakeOrderRepository implements OrderRepository {
        private final List<String> saved = new ArrayList<>();

        @Override
        public void save(String orderId, double total) {
            this.saved.add(orderId);
        }

        @Override
        public List<String> findAll() {
            return List.copyOf(this.saved);
        }
    }

    /** Doble de prueba que cuenta las notificaciones emitidas. */
    private static class FakeNotifier implements OrderNotifier {
        private int notifications;

        @Override
        public void sendConfirmation(String destination, String orderId) {
            this.notifications++;
        }
    }

    @Test
    void aplicaImpuestoYDescuentoVipSobreElTotal() {
        FakeOrderRepository repository = new FakeOrderRepository();
        FakeNotifier notifier = new FakeNotifier();
        OrderService service = new OrderService(
                new TaxCalculator(0.19), repository, notifier, new VipDiscount());

        double total = service.processOrder("ORD-001", "vip@mail.com",
                List.of(100.0, 200.0, 50.0));

        // 350 + 19% = 416.50 ; 416.50 * 0.85 = 354.025
        assertEquals(354.025, total, DELTA);
    }

    @Test
    void noModificaElTotalCuandoElClienteNoTieneDescuento() {
        OrderService service = new OrderService(
                new TaxCalculator(0.19), new FakeOrderRepository(),
                new FakeNotifier(), new NoDiscount());

        double total = service.processOrder("ORD-002", "std@mail.com", List.of(100.0));

        assertEquals(119.0, total, DELTA);
    }

    @Test
    void persisteYNotificaExactamenteUnaVezPorOrden() {
        FakeOrderRepository repository = new FakeOrderRepository();
        FakeNotifier notifier = new FakeNotifier();
        OrderService service = new OrderService(
                new TaxCalculator(0.19), repository, notifier, new RegularDiscount());

        service.processOrder("ORD-003", "reg@mail.com", List.of(80.0, 120.0));

        assertEquals(1, repository.findAll().size());
        assertEquals(1, notifier.notifications);
    }
}
