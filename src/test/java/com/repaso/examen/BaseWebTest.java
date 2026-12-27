package com.repaso.examen;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.repaso.examen.repository.ProductRepository;

/**
 * Base común de los tests de endpoints. NO MODIFICAR.
 *
 * Los ficheros de la aplicación (importación, exportación y auditoría) se redirigen a una carpeta
 * temporal con propiedades de prueba, así que estos tests no tocan tus carpetas ni dependen de tus rutas.
 * Antes de cada test se vacía esa carpeta y se restaura el catálogo inicial (5 productos).
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class BaseWebTest {

    static final Path DIR;

    static {
        try {
            DIR = Files.createTempDirectory("examen-test");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static final Path IMPORT_FILE = DIR.resolve("import.csv");
    static final Path EXPORT_DIR = DIR.resolve("exports");
    static final Path AUDIT_FILE = DIR.resolve("logs").resolve("audit.log");

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) {
        registry.add("app.files.import-file", IMPORT_FILE::toString);
        registry.add("app.files.export-dir", EXPORT_DIR::toString);
        registry.add("app.files.audit-file", AUDIT_FILE::toString);
        registry.add("app.max-products", () -> "10");
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ProductRepository repository;

    @BeforeEach
    void restaurarEstado() throws IOException {
        repository.reset();
        try (Stream<Path> paths = Files.walk(DIR)) {
            for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
                if (!p.equals(DIR)) {
                    Files.delete(p);
                }
            }
        }
    }

    // ---------- Ayudas ----------

    /** JSON de un producto válido con ese nombre. */
    protected static String productoJson(String nombre) {
        return json("\"" + nombre + "\"", "10.5", "3", "\"HOME\"", proveedorJson());
    }

    protected static String proveedorJson() {
        return "{\"name\":\"Proveedor\",\"email\":\"prov@mail.com\",\"zipCode\":\"28001\"}";
    }

    /** Cada argumento es un literal JSON ya escrito (con sus comillas si es texto). */
    protected static String json(String name, String price, String stock, String category, String supplier) {
        return "{\"name\":" + name + ",\"description\":\"Una descripción\",\"price\":" + price
                + ",\"stock\":" + stock + ",\"category\":" + category + ",\"supplier\":" + supplier + "}";
    }

    /** Comprueba el formato común de ErrorResponse. */
    protected static ResultActions comprobarError(ResultActions r, int status, String error, String message, String path)
            throws Exception {
        return r.andExpect(status().is(status))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.error").value(error))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    /** Líneas del registro de auditoría (vacío si no existe). */
    protected static List<String> auditoria() throws IOException {
        return Files.exists(AUDIT_FILE) ? Files.readAllLines(AUDIT_FILE) : List.of();
    }

    /** Patrón de una línea de auditoría: {@code <fecha> | ACCION | id | nombre}. */
    protected static String patronAuditoria(String accion, long id, String nombre) {
        return "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}(:\\d{2}(\\.\\d+)?)? \\| " + accion + " \\| " + id + " \\| "
                + java.util.regex.Pattern.quote(nombre);
    }
}
