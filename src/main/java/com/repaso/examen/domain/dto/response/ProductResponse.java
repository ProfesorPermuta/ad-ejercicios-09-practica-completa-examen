package com.repaso.examen.domain.dto.response;

import java.math.BigDecimal;

/** Detalle de un producto. YA ESTÁ HECHO. {@code createdAt} es texto con formato {@code dd/MM/yyyy}. */
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        String category,
        String supplierName,
        String createdAt) {
}
