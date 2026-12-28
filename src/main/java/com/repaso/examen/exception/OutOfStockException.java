package com.repaso.examen.exception;

/**
 * No hay stock suficiente para la venta. YA ESTÁ HECHA.
 * Su mensaje es {@code Stock insuficiente de '<nombre>': hay <stock> y se piden <units>}.
 */
public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String name, int stock, int units) {
        super("Stock insuficiente de '" + name + "': hay " + stock + " y se piden " + units);
    }
}
