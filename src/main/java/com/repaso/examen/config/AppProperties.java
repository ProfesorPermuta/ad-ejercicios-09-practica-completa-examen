package com.repaso.examen.config;

import java.util.List;

/**
 * ESQUELETO DE LA CONFIGURACIÓN TIPADA (apartado 3). Es un record normal, SIN ninguna anotación:
 * los campos y su estructura ya están; los tests necesitan estos nombres.
 *
 * Tu trabajo: enlazarlo con las claves {@code app.*} del application.yml, registrarlo (ver
 * ExamenApplication), añadir las reglas de validación del apartado 3.2 (incluido el valor por
 * defecto de {@code maxProducts}) y escribir application.yml y application-prod.yml.
 */
public record AppProperties(
        String name,
        int maxProducts,
        String adminEmail,
        List<String> allowedOrigins,
        Files files,
        Security security) {

    /** Rutas de los ficheros (app.files.*). */
    public record Files(String importFile, String exportDir, String auditFile) {
    }

    /** Datos de seguridad (app.security.*). */
    public record Security(int tokenExpiration, String secret) {
    }
}
