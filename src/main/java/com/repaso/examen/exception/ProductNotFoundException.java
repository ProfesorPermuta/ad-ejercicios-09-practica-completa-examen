package com.repaso.examen.exception;

/**
 * El producto con ese id no existe. YA ESTÁ HECHA. Su mensaje es {@code Producto <id> no encontrado}.
 * La lanza tu servicio; tu @RestControllerAdvice la convierte en un 404.
 */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(long id) {
        super("Producto " + id + " no encontrado");
    }
}
