package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.jayway.jsonpath.JsonPath;

@DisplayName("5.10 POST /api/products/export")
class Endpoint10ExportTest extends BaseWebTest {

    private static final Path CSV = EXPORT_DIR.resolve("productos.csv");
    private static final Path RESPALDO = EXPORT_DIR.resolve("backup").resolve("productos.csv");

    private String exportar() throws Exception {
        return mvc.perform(post("/api/products/export"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private static List<String> lineas(Path ruta) throws Exception {
        return Files.readAllLines(ruta, StandardCharsets.ISO_8859_1);
    }

    @Test
    @DisplayName("Responde con la ruta del fichero escrito y el número de filas")
    void respuesta() throws Exception {
        String json = exportar();
        assertThat(Path.of(JsonPath.<String>read(json, "$.file"))).isEqualTo(CSV);
        assertThat(JsonPath.<Integer>read(json, "$.rows")).isEqualTo(5);
    }

    @Test
    @DisplayName("Crea la carpeta de exportación si no existe")
    void creaLaCarpeta() throws Exception {
        assertThat(EXPORT_DIR).doesNotExist();
        exportar();
        assertThat(CSV).isRegularFile();
    }

    @Test
    @DisplayName("Cabecera y una línea por producto, en orden de id, con separador ;")
    void contenido() throws Exception {
        exportar();
        List<String> l = lineas(CSV);
        assertThat(l).hasSize(6);
        assertThat(l.get(0)).isEqualTo("id;nombre;precio;stock;categoria;proveedor");
        assertThat(l.get(1)).isEqualTo("1;Portátil 14\";799.00;8;ELECTRONICS;TecnoMayor");
        assertThat(l.get(2)).isEqualTo("2;Silla de oficina;129.90;15;HOME;Muebles Norte");
        assertThat(l.get(5)).isEqualTo("5;Altavoz inteligente;59.00;12;ELECTRONICS;TecnoMayor");
    }

    @Test
    @DisplayName("No se exportan la descripción ni el coste interno")
    void sinDatosInternos() throws Exception {
        exportar();
        String todo = String.join("\n", lineas(CSV));
        assertThat(todo).doesNotContain("Ultraligero").doesNotContain("610.00").doesNotContain("80.00");
    }

    @Test
    @DisplayName("El fichero está en ISO-8859-1: la á ocupa 1 byte y no hay secuencias UTF-8")
    void codificacion() throws Exception {
        exportar();
        byte[] bytes = Files.readAllBytes(CSV);
        assertThat(bytes).contains((byte) 0xE1);
        assertThat(bytes).doesNotContain((byte) 0xC3);
    }

    @Test
    @DisplayName("Con el catálogo vacío solo escribe la cabecera")
    void catalogoVacio() throws Exception {
        for (long id = 1; id <= 5; id++) {
            repository.delete(id);
        }
        String json = exportar();
        assertThat(JsonPath.<Integer>read(json, "$.rows")).isEqualTo(0);
        assertThat(lineas(CSV)).containsExactly("id;nombre;precio;stock;categoria;proveedor");
    }

    @Test
    @DisplayName("La primera exportación no crea respaldo")
    void sinRespaldoLaPrimeraVez() throws Exception {
        exportar();
        assertThat(RESPALDO).doesNotExist();
    }

    @Test
    @DisplayName("La segunda exportación mueve la anterior a backup/productos.csv")
    void respaldo() throws Exception {
        exportar();
        repository.delete(3);
        String json = exportar();
        assertThat(JsonPath.<Integer>read(json, "$.rows")).isEqualTo(4);
        assertThat(lineas(RESPALDO)).hasSize(6);
        assertThat(lineas(CSV)).hasSize(5);
        assertThat(String.join("\n", lineas(CSV))).doesNotContain("El Quijote");
        assertThat(String.join("\n", lineas(RESPALDO))).contains("El Quijote");
    }

    @Test
    @DisplayName("Una tercera exportación sustituye el respaldo anterior (sin error)")
    void respaldoSeSustituye() throws Exception {
        exportar();
        repository.delete(3);
        exportar();
        repository.delete(4);
        exportar();
        assertThat(lineas(RESPALDO)).hasSize(5);
        assertThat(lineas(CSV)).hasSize(4);
    }

    @Test
    @DisplayName("Sobrescribe la exportación anterior (no se acumulan líneas)")
    void sobrescribe() throws Exception {
        exportar();
        exportar();
        assertThat(lineas(CSV)).hasSize(6);
    }

    @Test
    @DisplayName("Los productos nuevos aparecen en la exportación")
    void incluyeNuevos() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json").content(productoJson("Nuevo")))
                .andExpect(status().isCreated());
        String json = exportar();
        assertThat(JsonPath.<Integer>read(json, "$.rows")).isEqualTo(6);
        assertThat(lineas(CSV).get(6)).isEqualTo("6;Nuevo;10.5;3;HOME;Proveedor");
        mvc.perform(post("/api/products/export")).andExpect(jsonPath("$.rows").value(6));
    }
}
