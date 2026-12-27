package com.repaso.examen;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.nio.file.Files;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

@DisplayName("Apartado 6: gestión centralizada de errores")
class ErroresTest extends BaseWebTest {

    @Test
    @DisplayName("Un fallo inesperado -> 500 con mensaje genérico y sin detalles internos")
    void error500() throws Exception {
        // Hacemos que la ruta del registro de auditoría sea una CARPETA: escribir en ella lanza una IOException.
        Files.createDirectories(AUDIT_FILE);
        comprobarError(mvc.perform(post("/api/products/1/sell")),
                500, "Internal Server Error", "Error interno del servidor", "/api/products/1/sell")
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(content().string(not(containsString("audit.log"))))
                .andExpect(content().string(not(containsString(DIR.toString().replace("\\", "\\\\")))))
                .andExpect(content().string(not(containsString("Exception"))));
    }

    @Test
    @DisplayName("El handler genérico no pisa a los demás: 404, 409 y 400 conservan su código")
    void noPisaALosDemas() throws Exception {
        comprobarError(mvc.perform(get("/api/products/999")),
                404, "Not Found", "Producto 999 no encontrado", "/api/products/999");
        comprobarError(mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson("El Quijote"))),
                409, "Conflict", "Ya existe un producto con el nombre 'El Quijote'", "/api/products");
        comprobarError(mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{")),
                400, "Bad Request", "El cuerpo de la petición no es válido", "/api/products");
        comprobarError(mvc.perform(get("/api/products/abc")),
                400, "Bad Request", "El parámetro 'id' tiene un valor no válido", "/api/products/abc");
    }

    @Test
    @DisplayName("errors solo aparece en los errores de validación")
    void erroresSoloEnValidacion() throws Exception {
        mvc.perform(get("/api/products/999")).andExpect(jsonPath("$.errors").doesNotExist());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(jsonPath("$.errors").doesNotExist());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    @DisplayName("El timestamp es una fecha y hora ISO (LocalDateTime)")
    void timestampIso() throws Exception {
        String json = mvc.perform(get("/api/products/999")).andReturn().getResponse().getContentAsString();
        String ts = com.jayway.jsonpath.JsonPath.read(json, "$.timestamp");
        java.time.LocalDateTime.parse(ts);
    }
}
