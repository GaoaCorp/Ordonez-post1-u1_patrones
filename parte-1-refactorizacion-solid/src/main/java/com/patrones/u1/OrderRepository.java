package com.patrones.u1;

import java.util.List;

/**
 * Abstraccion de la persistencia de ordenes.
 *
 * <p>Permite que la logica de negocio dependa del contrato de almacenamiento
 * y no del mecanismo concreto (memoria, JDBC, archivo), que es exactamente lo
 * que exige DIP.
 */
public interface OrderRepository {

    /**
     * Persiste una orden y su total definitivo.
     *
     * @param orderId identificador de la orden
     * @param total   total ya calculado y con descuento aplicado
     */
    void save(String orderId, double total);

    /** @return copia inmutable de las ordenes registradas */
    List<String> findAll();
}
