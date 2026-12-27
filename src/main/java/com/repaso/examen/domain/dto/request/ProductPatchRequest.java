package com.repaso.examen.domain.dto.request;

import java.math.BigDecimal;

/**
 * Cuerpo de PATCH: todos los campos son opcionales ({@code null} = no viene).
 * Las validaciones (apartado 5.6) las añades tú.
 */
public record ProductPatchRequest(
        String name,
        String description,
        BigDecimal price,
        Integer stock) {
}
