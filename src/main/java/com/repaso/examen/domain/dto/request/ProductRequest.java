package com.repaso.examen.domain.dto.request;

import java.math.BigDecimal;

import com.repaso.examen.domain.entity.Category;

/**
 * Cuerpo de POST y PUT. El esqueleto no tiene ninguna validación: las reglas del
 * enunciado (apartado 5.4) las añades tú. {@code stock} es {@code Integer} para poder detectar que falta.
 */
public record ProductRequest(
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Category category,
        SupplierRequest supplier) {
}
