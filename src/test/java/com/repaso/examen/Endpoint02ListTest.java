package com.repaso.examen;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("5.2 GET /api/products")
class Endpoint02ListTest extends BaseWebTest {

    @Test
    @DisplayName("Sin filtros: los 5 productos en orden de id, como ProductSummaryResponse")
    void todos() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].label").value("Portátil 14\" [ELECTRONICS]"))
                .andExpect(jsonPath("$[0].price").value(799.00))
                .andExpect(jsonPath("$[4].id").value(5))
                .andExpect(jsonPath("$[4].label").value("Altavoz inteligente [ELECTRONICS]"));
    }

    @Test
    @DisplayName("El listado solo lleva id, label y price (nada de stock ni coste interno)")
    void soloLosCamposDelResumen() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stock").doesNotExist())
                .andExpect(jsonPath("$[0].internalCost").doesNotExist())
                .andExpect(jsonPath("$[0].name").doesNotExist());
    }

    @Test
    @DisplayName("category filtra por categoría")
    void filtroCategoria() throws Exception {
        mvc.perform(get("/api/products").param("category", "ELECTRONICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(5));
    }

    @Test
    @DisplayName("name filtra por texto contenido, sin distinguir mayúsculas")
    void filtroNombre() throws Exception {
        mvc.perform(get("/api/products").param("name", "SILLA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    @DisplayName("maxPrice incluye el precio igual (<=)")
    void filtroPrecio() throws Exception {
        mvc.perform(get("/api/products").param("maxPrice", "34.50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[1].id").value(4));
    }

    @Test
    @DisplayName("limit corta el número de resultados")
    void limite() throws Exception {
        mvc.perform(get("/api/products").param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @DisplayName("Los filtros se combinan")
    void filtrosCombinados() throws Exception {
        mvc.perform(get("/api/products").param("category", "ELECTRONICS").param("maxPrice", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(5));
    }

    @Test
    @DisplayName("Sin resultados: 200 con una lista vacía")
    void sinResultados() throws Exception {
        mvc.perform(get("/api/products").param("name", "no-existe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("limit=0 -> 400 con Error de validación")
    void limiteCero() throws Exception {
        comprobarError(mvc.perform(get("/api/products").param("limit", "0")),
                400, "Bad Request", "Error de validación", "/api/products")
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    @DisplayName("limit=muchos -> 400 con mensaje de tipo incorrecto")
    void limiteNoNumerico() throws Exception {
        comprobarError(mvc.perform(get("/api/products").param("limit", "muchos")),
                400, "Bad Request", "El parámetro 'limit' tiene un valor no válido", "/api/products");
    }

    @Test
    @DisplayName("category inexistente -> 400 con mensaje de tipo incorrecto")
    void categoriaInexistente() throws Exception {
        comprobarError(mvc.perform(get("/api/products").param("category", "TOYS")),
                400, "Bad Request", "El parámetro 'category' tiene un valor no válido", "/api/products");
    }

    @Test
    @DisplayName("maxPrice no numérico -> 400")
    void precioNoNumerico() throws Exception {
        comprobarError(mvc.perform(get("/api/products").param("maxPrice", "barato")),
                400, "Bad Request", "El parámetro 'maxPrice' tiene un valor no válido", "/api/products");
    }
}
