package com.patrones.u1;

/**
 * Abstraccion del canal de notificacion al cliente.
 *
 * <p>Aisla a la logica de negocio del medio concreto (correo, SMS, webhook),
 * cumpliendo DIP y dejando la puerta abierta a nuevos canales (OCP).
 */
public interface OrderNotifier {

    /**
     * Notifica al cliente la confirmacion de su orden.
     *
     * @param destination direccion o identificador del destinatario
     * @param orderId     identificador de la orden confirmada
     */
    void sendConfirmation(String destination, String orderId);
}
