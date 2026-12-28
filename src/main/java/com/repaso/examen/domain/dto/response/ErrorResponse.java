package com.repaso.examen.domain.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuerpo de todos los errores (apartado 2.2). YA ESTÁ HECHO.
 * {@code errors} solo se rellena en los errores de validación; en el resto va a {@code null}.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp,
        Map<String, String> errors) {
}
