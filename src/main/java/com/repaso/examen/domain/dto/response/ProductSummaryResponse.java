package com.repaso.examen.domain.dto.response;

import java.math.BigDecimal;

/** Elemento del listado. YA ESTÁ HECHO. */
public record ProductSummaryResponse(Long id, String label, BigDecimal price) {
}
