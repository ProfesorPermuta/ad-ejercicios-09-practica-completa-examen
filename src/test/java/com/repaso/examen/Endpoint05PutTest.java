package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import com.repaso.examen.domain.entity.Product;

@DisplayName("5.5 PUT /api/products/{id}")
class Endpoint05PutTest extends BaseWebTest {

    private ResultActions reemplazar(String id, String cuerpo) throws Exception {
        return mvc.perform(put("/api/products/" + id).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private static final String NUEVO = json("\"Silla de oficina Pro\"", "149.90", "10", "\"HOME\"",
            "{\"name\":\"Muebles Norte\",\"email\":\"info@mueblesnorte.com\",\"zipCode\":\"48001\"}");

    @Test
    @DisplayName("200 con el producto actualizado")
    void actualiza() throws Exception {
        reemplazar("2", NUEVO)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Silla de oficina Pro"))
                .andExpect(jsonPath("$.price").value(149.90))
                .andExpect(jsonPath("$.stock").value(10))
                .andExpect(jsonPath("$.supplierName").value("Muebles Norte"))
                .andExpect(jsonPath("$.internalCost").doesNotExist());
        mvc.perform(get("/api/products/2")).andExpect(jsonPath("$.name").value("Silla de oficina Pro"));
    }

    @Test
    @DisplayName("Nunca cambia id, createdAt ni internalCost")
    void camposIntocables() throws Exception {
        reemplazar("2", NUEVO).andExpect(status().isOk());
        Product p = repository.findById(2).orElseThrow();
        assertThat(p.getId()).isEqualTo(2L);
        assertThat(p.getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 1, 15, 10, 0));
        assertThat(p.getInternalCost()).isEqualByComparingTo(new BigDecimal("80.00"));
        assertThat(repository.count()).isEqualTo(5);
    }

    @Test
    @DisplayName("Puede conservar su propio nombre (no cuenta como duplicado)")
    void mismoNombre() throws Exception {
        reemplazar("2", json("\"Silla de oficina\"", "99", "1", "\"HOME\"", proveedorJson()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("No añade nada a la auditoría")
    void sinAuditoria() throws Exception {
        reemplazar("2", NUEVO).andExpect(status().isOk());
        assertThat(auditoria()).isEmpty();
    }

    @Test
    @DisplayName("404 si el producto no existe")
    void noExiste() throws Exception {
        comprobarError(reemplazar("999", NUEVO),
                404, "Not Found", "Producto 999 no encontrado", "/api/products/999");
    }

    @Test
    @DisplayName("Mismas validaciones que el POST -> 400 con errors")
    void validacion() throws Exception {
        comprobarError(reemplazar("2", json("\"A\"", "-1", "1", "\"HOME\"",
                "{\"name\":\"P\",\"email\":\"p@mail.com\",\"zipCode\":\"1\"}")),
                400, "Bad Request", "Error de validación", "/api/products/2")
                .andExpect(jsonPath("$.errors.name").isNotEmpty())
                .andExpect(jsonPath("$.errors.price").isNotEmpty())
                .andExpect(jsonPath("$.errors['supplier.zipCode']").isNotEmpty());
        assertThat(repository.findById(2).orElseThrow().getName()).isEqualTo("Silla de oficina");
    }

    @Test
    @DisplayName("id = 0 -> 400")
    void idInvalido() throws Exception {
        reemplazar("0", NUEVO).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("JSON ilegible -> 400 con mensaje propio")
    void jsonIlegible() throws Exception {
        comprobarError(reemplazar("2", "{"),
                400, "Bad Request", "El cuerpo de la petición no es válido", "/api/products/2");
    }
}
