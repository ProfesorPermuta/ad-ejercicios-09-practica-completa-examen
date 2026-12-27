package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import com.repaso.examen.domain.entity.Product;

@DisplayName("5.6 PATCH /api/products/{id}")
class Endpoint06PatchTest extends BaseWebTest {

    private ResultActions modificar(String id, String cuerpo) throws Exception {
        return mvc.perform(patch("/api/products/" + id).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @Test
    @DisplayName("Solo cambia el campo enviado; los demás se conservan")
    void soloElPrecio() throws Exception {
        modificar("2", "{\"price\":139.90}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(139.90))
                .andExpect(jsonPath("$.name").value("Silla de oficina"))
                .andExpect(jsonPath("$.description").value("Ergonómica con reposabrazos"))
                .andExpect(jsonPath("$.stock").value(15))
                .andExpect(jsonPath("$.category").value("HOME"))
                .andExpect(jsonPath("$.supplierName").value("Muebles Norte"));
    }

    @Test
    @DisplayName("Puede cambiar varios campos a la vez")
    void variosCampos() throws Exception {
        modificar("2", "{\"name\":\"Silla gamer\",\"description\":\"Con luces\",\"price\":200,\"stock\":3}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Silla gamer"))
                .andExpect(jsonPath("$.description").value("Con luces"))
                .andExpect(jsonPath("$.price").value(200))
                .andExpect(jsonPath("$.stock").value(3));
    }

    @Test
    @DisplayName("stock = 0 es un valor válido y se aplica (no se confunde con 'no enviado')")
    void stockCero() throws Exception {
        modificar("2", "{\"stock\":0}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(0));
    }

    @Test
    @DisplayName("Un cuerpo vacío {} no cambia nada")
    void cuerpoVacio() throws Exception {
        modificar("2", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Silla de oficina"))
                .andExpect(jsonPath("$.stock").value(15));
    }

    @Test
    @DisplayName("Nunca toca id, createdAt, internalCost, category ni supplier")
    void camposIntocables() throws Exception {
        modificar("2", "{\"name\":\"Otro nombre\"}").andExpect(status().isOk());
        Product p = repository.findById(2).orElseThrow();
        assertThat(p.getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 1, 15, 10, 0));
        assertThat(p.getInternalCost()).isEqualByComparingTo(new BigDecimal("80.00"));
        assertThat(p.getSupplier().getName()).isEqualTo("Muebles Norte");
        assertThat(p.getSupplier().getZipCode()).isEqualTo("48001");
    }

    @Test
    @DisplayName("Valida solo los campos enviados: price=0 -> 400 en price")
    void precioInvalido() throws Exception {
        comprobarError(modificar("2", "{\"price\":0}"),
                400, "Bad Request", "Error de validación", "/api/products/2")
                .andExpect(jsonPath("$.errors.price").isNotEmpty())
                .andExpect(jsonPath("$.errors.name").doesNotExist());
    }

    @Test
    @DisplayName("name corto, stock negativo y description larga -> 400")
    void otrosInvalidos() throws Exception {
        modificar("2", "{\"name\":\"A\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").isNotEmpty());
        modificar("2", "{\"stock\":-1}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.stock").isNotEmpty());
        modificar("2", "{\"description\":\"" + "d".repeat(201) + "\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").isNotEmpty());
        assertThat(repository.findById(2).orElseThrow().getStock()).isEqualTo(15);
    }

    @Test
    @DisplayName("404 si el producto no existe")
    void noExiste() throws Exception {
        comprobarError(modificar("999", "{\"price\":5}"),
                404, "Not Found", "Producto 999 no encontrado", "/api/products/999");
    }

    @Test
    @DisplayName("id = 0 -> 400")
    void idInvalido() throws Exception {
        modificar("0", "{\"price\":5}").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("JSON ilegible -> 400 con mensaje propio")
    void jsonIlegible() throws Exception {
        comprobarError(modificar("2", "{\"price\":\"caro\"}"),
                400, "Bad Request", "El cuerpo de la petición no es válido", "/api/products/2");
    }
}
