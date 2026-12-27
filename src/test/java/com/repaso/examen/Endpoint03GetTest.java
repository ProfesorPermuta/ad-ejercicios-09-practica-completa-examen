package com.repaso.examen;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("5.3 GET /api/products/{id}")
class Endpoint03GetTest extends BaseWebTest {

    @Test
    @DisplayName("200 con el ProductResponse completo")
    void existente() throws Exception {
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Portátil 14\""))
                .andExpect(jsonPath("$.description").value("Ultraligero, 16 GB de RAM"))
                .andExpect(jsonPath("$.price").value(799.00))
                .andExpect(jsonPath("$.stock").value(8))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.supplierName").value("TecnoMayor"))
                .andExpect(jsonPath("$.createdAt").value("15/01/2026"));
    }

    @Test
    @DisplayName("No expone la entidad: ni internalCost ni el objeto supplier")
    void noExponeLaEntidad() throws Exception {
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.internalCost").doesNotExist())
                .andExpect(jsonPath("$.supplier").doesNotExist());
    }

    @Test
    @DisplayName("404 si no existe, con ErrorResponse")
    void noExiste() throws Exception {
        comprobarError(mvc.perform(get("/api/products/999")),
                404, "Not Found", "Producto 999 no encontrado", "/api/products/999")
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @DisplayName("id = 0 -> 400 (el id debe ser positivo)")
    void idCero() throws Exception {
        comprobarError(mvc.perform(get("/api/products/0")),
                400, "Bad Request", "Error de validación", "/api/products/0")
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    @DisplayName("id negativo -> 400")
    void idNegativo() throws Exception {
        mvc.perform(get("/api/products/-3")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("id no numérico -> 400 con mensaje de tipo incorrecto")
    void idNoNumerico() throws Exception {
        comprobarError(mvc.perform(get("/api/products/abc")),
                400, "Bad Request", "El parámetro 'id' tiene un valor no válido", "/api/products/abc");
    }
}
