package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Apartado 3.3. Lee tu application.yml y tu application-prod.yml reales. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
@DisplayName("Apartado 3.3: perfil prod")
class ConfiguracionPerfilProdTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private Environment env;

    @Test
    @DisplayName("Con el perfil prod cambian el nombre y el máximo de productos")
    void nombreYMaximo() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TiendaOnline (prod)"))
                .andExpect(jsonPath("$.maxProducts").value(1000));
    }

    @Test
    @DisplayName("allowed-origins se REEMPLAZA (no se fusiona): solo https://tienda.com")
    void origenes() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(jsonPath("$.allowedOrigins.length()").value(1))
                .andExpect(jsonPath("$.allowedOrigins[0]").value("https://tienda.com"));
    }

    @Test
    @DisplayName("El resto de valores se heredan del perfil por defecto")
    void heredados() throws Exception {
        mvc.perform(get("/api/info")).andExpect(jsonPath("$.adminEmail").value("admin@tienda.com"));
        assertThat(env.getProperty("app.security.token-expiration")).isEqualTo("3600");
        assertThat(env.getProperty("app.files.import-file")).isEqualTo("data/productos.csv");
        assertThat(env.getProperty("app.files.audit-file")).isEqualTo("logs/audit.log");
    }

    @Test
    @DisplayName("La carpeta de exportación es exports-prod")
    void carpetaExportacion() {
        assertThat(env.getProperty("app.files.export-dir")).isEqualTo("exports-prod");
    }

    @Test
    @DisplayName("app.security.secret sale de APP_SECRET; si no existe, 'cambiame'")
    void secreto() {
        String variable = System.getenv("APP_SECRET");
        assumeTrue(variable == null, "La variable de entorno APP_SECRET está definida en esta máquina");
        assertThat(env.getProperty("app.security.secret")).isEqualTo("cambiame");
    }
}
