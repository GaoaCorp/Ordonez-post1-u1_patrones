package com.patrones.u1;

/**
 * Implementacion de {@link OrderNotifier} que confirma ordenes por correo.
 *
 * <p>Unica responsabilidad: construir y enviar el mensaje de confirmacion.
 */
public class EmailNotifier implements OrderNotifier {

    @Override
    public void sendConfirmation(String destination, String orderId) {
        System.out.println("[EMAIL] Enviando a " + destination
                + " confirmacion de orden " + orderId);
    }
}
