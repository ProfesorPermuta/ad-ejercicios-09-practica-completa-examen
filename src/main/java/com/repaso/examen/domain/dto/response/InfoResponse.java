package com.repaso.examen.domain.dto.response;

import java.util.List;

/** Respuesta de GET /api/info. YA ESTÁ HECHO. */
public record InfoResponse(String name, int maxProducts, String adminEmail, List<String> allowedOrigins) {
}
