package com.repaso.examen;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Lee tu application.yml real (no redirige nada): comprueba también que los valores del apartado 3.1 están bien. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("5.1 GET /api/info")
class Endpoint01InfoTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("200 con name, maxProducts, adminEmail y allowedOrigins del application.yml")
    void devuelveLaConfiguracion() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TiendaOnline"))
                .andExpect(jsonPath("$.maxProducts").value(10))
                .andExpect(jsonPath("$.adminEmail").value("admin@tienda.com"))
                .andExpect(jsonPath("$.allowedOrigins.length()").value(2))
                .andExpect(jsonPath("$.allowedOrigins[0]").value("http://localhost:3000"))
                .andExpect(jsonPath("$.allowedOrigins[1]").value("https://tienda.com"));
    }

    @Test
    @DisplayName("No aparece nada de security ni de files (ni el secreto)")
    void noExponeDatosInternos() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.security").doesNotExist())
                .andExpect(jsonPath("$.files").doesNotExist())
                .andExpect(jsonPath("$.secret").doesNotExist())
                .andExpect(content().string(not(containsString("s3cr3t"))))
                .andExpect(content().string(not(containsString("audit"))));
    }
}
