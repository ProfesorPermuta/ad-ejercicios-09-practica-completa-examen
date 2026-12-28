package com.repaso.examen.exception;

/**
 * Ya existe un producto con ese nombre. YA ESTÁ HECHA.
 * Su mensaje es {@code Ya existe un producto con el nombre '<nombre>'}.
 */
public class DuplicateProductException extends RuntimeException {
    public DuplicateProductException(String name) {
        super("Ya existe un producto con el nombre '" + name + "'");
    }
}
