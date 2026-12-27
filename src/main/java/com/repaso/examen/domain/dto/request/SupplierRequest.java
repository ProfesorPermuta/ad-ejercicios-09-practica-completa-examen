package com.repaso.examen.domain.dto.request;

/**
 * Proveedor dentro de {@link ProductRequest}. El esqueleto no tiene ninguna validación:
 * las reglas del enunciado (apartado 5.4) las añades tú.
 */
public record SupplierRequest(String name, String email, String zipCode) {
}
