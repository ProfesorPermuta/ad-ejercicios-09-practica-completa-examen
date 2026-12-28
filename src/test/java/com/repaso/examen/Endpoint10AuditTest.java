package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

@DisplayName("5.10 GET /api/audit")
class Endpoint10AuditTest extends BaseWebTest {

    private static void escribirAuditoria(int lineas) throws Exception {
        Files.createDirectories(AUDIT_FILE.getParent());
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= lineas; i++) {
            sb.append("2026-12-27T10:00:0").append(i).append(" | SELL | 1 | Línea ").append(i).append('\n');
        }
        Files.writeString(AUDIT_FILE, sb.toString());
    }

    @Test
    @DisplayName("Si el fichero no existe: 200 con []")
    void sinFichero() throws Exception {
        mvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Por defecto devuelve las 5 últimas líneas, en su orden original")
    void porDefectoCinco() throws Exception {
        escribirAuditoria(7);
        mvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0]").value("2026-12-27T10:00:03 | SELL | 1 | Línea 3"))
                .andExpect(jsonPath("$[4]").value("2026-12-27T10:00:07 | SELL | 1 | Línea 7"));
    }

    @Test
    @DisplayName("last=2 devuelve las dos últimas")
    void ultimasDos() throws Exception {
        escribirAuditoria(7);
        mvc.perform(get("/api/audit").param("last", "2"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0]").value("2026-12-27T10:00:06 | SELL | 1 | Línea 6"))
                .andExpect(jsonPath("$[1]").value("2026-12-27T10:00:07 | SELL | 1 | Línea 7"));
    }

    @Test
    @DisplayName("Si hay menos líneas que last, devuelve todas")
    void menosLineas() throws Exception {
        escribirAuditoria(3);
        mvc.perform(get("/api/audit").param("last", "100"))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0]").value("2026-12-27T10:00:01 | SELL | 1 | Línea 1"));
    }

    @Test
    @DisplayName("Registra las operaciones reales: DELETE, SELL y CREATE, en ese orden")
    void operacionesReales() throws Exception {
        mvc.perform(delete("/api/products/3")).andExpect(status().isNoContent());
        mvc.perform(post("/api/products/1/sell")).andExpect(status().isOk());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(productoJson("Nuevo")))
                .andExpect(status().isCreated());

        assertThat(auditoria()).hasSize(3);
        mvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
        String json = mvc.perform(get("/api/audit")).andReturn().getResponse().getContentAsString();
        assertThat(com.jayway.jsonpath.JsonPath.<String>read(json, "$[0]"))
                .matches(patronAuditoria("DELETE", 3, "El Quijote"));
        assertThat(com.jayway.jsonpath.JsonPath.<String>read(json, "$[1]"))
                .matches(patronAuditoria("SELL", 1, "Portátil 14\""));
        assertThat(com.jayway.jsonpath.JsonPath.<String>read(json, "$[2]"))
                .matches(patronAuditoria("CREATE", 6, "Nuevo"));
    }

    @Test
    @DisplayName("Cada acción deja una línea terminada en salto de línea (se añade, no se sobrescribe)")
    void seAnade() throws Exception {
        mvc.perform(post("/api/products/1/sell")).andExpect(status().isOk());
        mvc.perform(post("/api/products/1/sell")).andExpect(status().isOk());
        assertThat(auditoria()).hasSize(2);
        assertThat(Files.readString(AUDIT_FILE)).endsWith("\n");
    }

    @Test
    @DisplayName("last=0 -> 400 con Error de validación")
    void ultimasCero() throws Exception {
        comprobarError(mvc.perform(get("/api/audit").param("last", "0")),
                400, "Bad Request", "Error de validación", "/api/audit")
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    @DisplayName("last no numérico -> 400 con mensaje de tipo incorrecto")
    void ultimasNoNumerico() throws Exception {
        comprobarError(mvc.perform(get("/api/audit").param("last", "todas")),
                400, "Bad Request", "El parámetro 'last' tiene un valor no válido", "/api/audit");
    }

    /** Expresión regular del apartado 7.1 del enunciado. */
    private static final String LINEA = "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}(:\\d{2}(\\.\\d+)?)? \\| (CREATE|SELL|DELETE) \\| \\d+ \\| .+$";

    @Test
    @DisplayName("Apartado 7: cada línea cumple la expresión regular del enunciado, en UTF-8 y sin líneas en blanco")
    void formatoDelEnunciado() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(productoJson("Café ñandú")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/products/1/sell").param("units", "2")).andExpect(status().isOk());
        mvc.perform(delete("/api/products/3")).andExpect(status().isNoContent());
        Files.writeString(IMPORT_FILE, "nombre;precio;stock;categoria\nMesa;10;1;HOME\nSilla;10;1;HOME\n");
        mvc.perform(post("/api/products/import")).andExpect(status().isOk());

        String contenido = Files.readString(AUDIT_FILE, java.nio.charset.StandardCharsets.UTF_8);
        assertThat(contenido).endsWith("\n").doesNotContain("\n\n").doesNotContain("\r\r");
        java.util.List<String> lineas = Files.readAllLines(AUDIT_FILE, java.nio.charset.StandardCharsets.UTF_8);
        assertThat(lineas).hasSize(5).allSatisfy(l -> assertThat(l).matches(LINEA));
        assertThat(lineas.get(0)).matches(patronAuditoria("CREATE", 6, "Café ñandú"));
        assertThat(lineas.get(1)).matches(patronAuditoria("SELL", 1, "Portátil 14\""));
        assertThat(lineas.get(2)).matches(patronAuditoria("DELETE", 3, "El Quijote"));
        assertThat(lineas.get(3)).matches(patronAuditoria("CREATE", 7, "Mesa"));
        assertThat(lineas.get(4)).matches(patronAuditoria("CREATE", 8, "Silla"));
    }

    @Test
    @DisplayName("Apartado 7.2: las operaciones que fallan o que no se registran no dejan ninguna línea")
    void soloSeRegistraLoQueSeHaceBien() throws Exception {
        mvc.perform(get("/api/products/1")).andExpect(status().isOk());
        mvc.perform(get("/api/products/999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/products/4/sell")).andExpect(status().isConflict());
        mvc.perform(delete("/api/products/999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(productoJson("El Quijote")))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/products/export")).andExpect(status().isOk());
        assertThat(AUDIT_FILE).doesNotExist();
    }
}
