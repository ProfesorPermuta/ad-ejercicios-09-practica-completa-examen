package com.repaso.examen.domain.dto.response;

/** Respuesta de POST /api/products/export. YA ESTÁ HECHO. */
public record ExportResponse(String file, int rows) {
}
