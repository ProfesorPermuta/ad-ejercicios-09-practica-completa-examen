package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("5.7 POST /api/products/{id}/sell")
class Endpoint07SellTest extends BaseWebTest {

    @Test
    @DisplayName("Sin units vende 1: el stock baja de 8 a 7")
    void porDefectoUna() throws Exception {
        mvc.perform(post("/api/products/1/sell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.stock").value(7));
        assertThat(repository.findById(1).orElseThrow().getStock()).isEqualTo(7);
    }

    @Test
    @DisplayName("units=3 descuenta 3")
    void variasUnidades() throws Exception {
        mvc.perform(post("/api/products/1/sell").param("units", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(5));
    }

    @Test
    @DisplayName("Se pueden vender exactamente todas las unidades (stock 0)")
    void todoElStock() throws Exception {
        mvc.perform(post("/api/products/1/sell").param("units", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(0));
    }

    @Test
    @DisplayName("Más unidades que stock -> 409 y el stock no cambia")
    void stockInsuficiente() throws Exception {
        comprobarError(mvc.perform(post("/api/products/2/sell").param("units", "16")),
                409, "Conflict", "Stock insuficiente de 'Silla de oficina': hay 15 y se piden 16",
                "/api/products/2/sell");
        assertThat(repository.findById(2).orElseThrow().getStock()).isEqualTo(15);
        assertThat(auditoria()).isEmpty();
    }

    @Test
    @DisplayName("Producto sin stock (id 4) -> 409")
    void sinStock() throws Exception {
        mvc.perform(post("/api/products/4/sell")).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Añade una línea SELL a la auditoría")
    void auditoriaSell() throws Exception {
        mvc.perform(post("/api/products/3/sell").param("units", "2")).andExpect(status().isOk());
        assertThat(auditoria()).hasSize(1);
        assertThat(auditoria().get(0)).matches(patronAuditoria("SELL", 3, "El Quijote"));
    }

    @Test
    @DisplayName("units=0 o negativo -> 400 con Error de validación")
    void unidadesInvalidas() throws Exception {
        comprobarError(mvc.perform(post("/api/products/1/sell").param("units", "0")),
                400, "Bad Request", "Error de validación", "/api/products/1/sell")
                .andExpect(jsonPath("$.errors").isNotEmpty());
        mvc.perform(post("/api/products/1/sell").param("units", "-2")).andExpect(status().isBadRequest());
        assertThat(repository.findById(1).orElseThrow().getStock()).isEqualTo(8);
    }

    @Test
    @DisplayName("units no numérico -> 400 con mensaje de tipo incorrecto")
    void unidadesNoNumericas() throws Exception {
        comprobarError(mvc.perform(post("/api/products/1/sell").param("units", "muchas")),
                400, "Bad Request", "El parámetro 'units' tiene un valor no válido", "/api/products/1/sell");
    }

    @Test
    @DisplayName("404 si el producto no existe")
    void noExiste() throws Exception {
        comprobarError(mvc.perform(post("/api/products/999/sell")),
                404, "Not Found", "Producto 999 no encontrado", "/api/products/999/sell");
    }

    @Test
    @DisplayName("id = 0 -> 400")
    void idInvalido() throws Exception {
        mvc.perform(post("/api/products/0/sell")).andExpect(status().isBadRequest());
    }
}
