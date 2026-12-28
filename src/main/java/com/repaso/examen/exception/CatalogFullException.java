package com.repaso.examen.exception;

/**
 * El catálogo ya tiene el máximo de productos. YA ESTÁ HECHA.
 * Su mensaje es {@code El catálogo está lleno (máximo <max> productos)}.
 */
public class CatalogFullException extends RuntimeException {
    public CatalogFullException(int max) {
        super("El catálogo está lleno (máximo " + max + " productos)");
    }
}
