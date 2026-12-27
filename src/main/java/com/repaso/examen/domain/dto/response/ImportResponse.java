package com.repaso.examen.domain.dto.response;

import java.util.List;

/** Respuesta de POST /api/products/import. YA ESTÁ HECHO. */
public record ImportResponse(int imported, List<String> errors) {
}
