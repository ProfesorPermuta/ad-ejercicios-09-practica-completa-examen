package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("5.7 DELETE /api/products/{id}")
class Endpoint07DeleteTest extends BaseWebTest {

    @Test
    @DisplayName("204 sin cuerpo, y el producto desaparece")
    void borra() throws Exception {
        mvc.perform(delete("/api/products/3"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(get("/api/products/3")).andExpect(status().isNotFound());
        assertThat(repository.count()).isEqualTo(4);
    }

    @Test
    @DisplayName("Añade una línea DELETE a la auditoría")
    void registraEnLaAuditoria() throws Exception {
        mvc.perform(delete("/api/products/5")).andExpect(status().isNoContent());
        assertThat(auditoria()).hasSize(1);
        assertThat(auditoria().get(0)).matches(patronAuditoria("DELETE", 5, "Altavoz inteligente"));
    }

    @Test
    @DisplayName("404 si no existe, y no se audita")
    void noExiste() throws Exception {
        comprobarError(mvc.perform(delete("/api/products/999")),
                404, "Not Found", "Producto 999 no encontrado", "/api/products/999");
        assertThat(auditoria()).isEmpty();
    }

    @Test
    @DisplayName("Borrar dos veces el mismo producto: 204 y luego 404")
    void dosVeces() throws Exception {
        mvc.perform(delete("/api/products/1")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/products/1")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("id = 0 -> 400")
    void idInvalido() throws Exception {
        mvc.perform(delete("/api/products/0")).andExpect(status().isBadRequest());
    }
}
