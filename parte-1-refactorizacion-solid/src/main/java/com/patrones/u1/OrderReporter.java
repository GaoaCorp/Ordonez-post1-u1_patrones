package com.patrones.u1;

import java.util.List;

/**
 * Genera la representacion textual del conjunto de ordenes.
 *
 * <p>Unica responsabilidad: presentacion. Se mantiene fuera de
 * {@link OrderService} porque el motivo de cambio de un reporte (formato,
 * idioma, destino de salida) no es el mismo que el de la logica de negocio.
 */
public class OrderReporter {

    /**
     * Imprime el reporte de ordenes en la salida estandar.
     *
     * @param orders ordenes ya registradas, tal como las entrega el repositorio
     */
    public void print(List<String> orders) {
        System.out.println("=== Reporte de Ordenes ===");
        orders.forEach(order -> System.out.println("  " + order));
    }
}
