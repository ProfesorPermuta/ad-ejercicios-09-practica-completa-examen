package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

@DisplayName("5.9 POST /api/products/import")
class Endpoint09ImportTest extends BaseWebTest {

    /** Mismo contenido que data/productos.csv. */
    private static final String CSV_ENTREGADO = """
            nombre;precio;stock;categoria
            Auriculares Bluetooth;39.90;25;ELECTRONICS
            Lámpara de mesa;24.50;10;HOME
            Novela de misterio;12.95;40;BOOKS

            Camiseta de algodón;15.00;60;CLOTHING
            Cafetera;89.00;abc;HOME
            Teclado mecánico;59.90;12
            Patinete;120.00;5;SPORTS
            Ratón inalámbrico;-5;10;ELECTRONICS
            Libro de cocina;18.50;20;books
            Auriculares Bluetooth;39.90;25;ELECTRONICS
            """;

    private ResultActions importar(String csv) throws Exception {
        Files.writeString(IMPORT_FILE, csv);
        return mvc.perform(post("/api/products/import"));
    }

    @Test
    @DisplayName("Con el CSV entregado: 5 importados y las 5 líneas erróneas, tal cual y en orden")
    void csvEntregado() throws Exception {
        importar(CSV_ENTREGADO)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(5))
                .andExpect(jsonPath("$.errors.length()").value(5))
                .andExpect(jsonPath("$.errors[0]").value("Cafetera;89.00;abc;HOME"))
                .andExpect(jsonPath("$.errors[1]").value("Teclado mecánico;59.90;12"))
                .andExpect(jsonPath("$.errors[2]").value("Patinete;120.00;5;SPORTS"))
                .andExpect(jsonPath("$.errors[3]").value("Ratón inalámbrico;-5;10;ELECTRONICS"))
                .andExpect(jsonPath("$.errors[4]").value("Auriculares Bluetooth;39.90;25;ELECTRONICS"));
        assertThat(repository.count()).isEqualTo(10);
    }

    @Test
    @DisplayName("Los productos importados quedan guardados con sus datos y proveedor 'Importado'")
    void productosImportados() throws Exception {
        importar(CSV_ENTREGADO).andExpect(status().isOk());
        mvc.perform(get("/api/products/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Auriculares Bluetooth"))
                .andExpect(jsonPath("$.price").value(39.90))
                .andExpect(jsonPath("$.stock").value(25))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.supplierName").value("Importado"));
        mvc.perform(get("/api/products/7"))
                .andExpect(jsonPath("$.name").value("Lámpara de mesa"));
    }

    @Test
    @DisplayName("La categoría se acepta en minúsculas ('books')")
    void categoriaMinusculas() throws Exception {
        importar(CSV_ENTREGADO).andExpect(status().isOk());
        mvc.perform(get("/api/products/10"))
                .andExpect(jsonPath("$.name").value("Libro de cocina"))
                .andExpect(jsonPath("$.category").value("BOOKS"));
    }

    @Test
    @DisplayName("Quita los espacios de los campos; ignora líneas vacías o en blanco")
    void espaciosYLineasVacias() throws Exception {
        importar("nombre;precio;stock;categoria\n  Mesa ; 10.5 ; 3 ; home \n\n   \n")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.errors.length()").value(0));
        mvc.perform(get("/api/products/6"))
                .andExpect(jsonPath("$.name").value("Mesa"))
                .andExpect(jsonPath("$.price").value(10.5))
                .andExpect(jsonPath("$.category").value("HOME"));
    }

    @Test
    @DisplayName("Una línea errónea se devuelve tal cual, con sus espacios")
    void lineaErroneaTalCual() throws Exception {
        importar("nombre;precio;stock;categoria\n  Mala ; x ; 3 ; home \n")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors[0]").value("  Mala ; x ; 3 ; home "));
    }

    @Test
    @DisplayName("Un último campo vacío (4 campos con categoría vacía) es una línea errónea")
    void campoFinalVacio() throws Exception {
        importar("nombre;precio;stock;categoria\nPablo;12.5;3;\n")
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors[0]").value("Pablo;12.5;3;"));
    }

    @Test
    @DisplayName("Precio cero, stock decimal y más de 4 campos son errores")
    void otrosErrores() throws Exception {
        importar("""
                nombre;precio;stock;categoria
                Gratis;0;3;HOME
                Medio;5;1.5;HOME
                Largo;5;1;HOME;extra
                Bueno;5;1;HOME
                """)
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.errors.length()").value(3));
    }

    @Test
    @DisplayName("Un producto repetido dentro del mismo fichero cuenta como error")
    void duplicadoEnElFichero() throws Exception {
        importar("""
                nombre;precio;stock;categoria
                Mesa;10;1;HOME
                mesa;11;2;HOME
                """)
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.errors[0]").value("mesa;11;2;HOME"));
    }

    @Test
    @DisplayName("Un nombre que ya existe en el catálogo cuenta como error")
    void duplicadoEnElCatalogo() throws Exception {
        importar("nombre;precio;stock;categoria\nEl Quijote;10;1;BOOKS\n")
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors[0]").value("El Quijote;10;1;BOOKS"));
    }

    @Test
    @DisplayName("Si el catálogo se llena, las líneas que no caben son errores y no se detiene la importación")
    void catalogoLleno() throws Exception {
        importar("""
                nombre;precio;stock;categoria
                P1;1;1;HOME
                P2;1;1;HOME
                P3;1;1;HOME
                P4;1;1;HOME
                P5;1;1;HOME
                P6;1;1;HOME
                P7;1;1;HOME
                """)
                .andExpect(jsonPath("$.imported").value(5))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[0]").value("P6;1;1;HOME"))
                .andExpect(jsonPath("$.errors[1]").value("P7;1;1;HOME"));
        assertThat(repository.count()).isEqualTo(10);
    }

    @Test
    @DisplayName("Solo la cabecera: 0 importados y sin errores")
    void soloCabecera() throws Exception {
        importar("nombre;precio;stock;categoria\n")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors.length()").value(0));
    }

    @Test
    @DisplayName("Cada producto importado añade una línea CREATE a la auditoría")
    void registraEnLaAuditoria() throws Exception {
        importar(CSV_ENTREGADO).andExpect(status().isOk());
        assertThat(auditoria()).hasSize(5);
        assertThat(auditoria().get(0)).matches(patronAuditoria("CREATE", 6, "Auriculares Bluetooth"));
        assertThat(auditoria().get(4)).matches(patronAuditoria("CREATE", 10, "Libro de cocina"));
    }

    @Test
    @DisplayName("Lee el fichero en UTF-8 (los acentos llegan bien)")
    void utf8() throws Exception {
        importar("nombre;precio;stock;categoria\nCafetería ñandú;3;1;HOME\n").andExpect(status().isOk());
        mvc.perform(get("/api/products/6")).andExpect(jsonPath("$.name").value("Cafetería ñandú"));
    }

    @Test
    @DisplayName("Si el fichero de importación no existe -> 404")
    void ficheroInexistente() throws Exception {
        mvc.perform(post("/api/products/import"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(startsWith("No existe el fichero de importación: ")))
                .andExpect(jsonPath("$.message").value(containsString("import.csv")))
                .andExpect(jsonPath("$.path").value("/api/products/import"));
    }

    @Test
    @DisplayName("Importar dos veces el mismo fichero: la segunda vez todo son duplicados")
    void dosVeces() throws Exception {
        Files.writeString(IMPORT_FILE, "nombre;precio;stock;categoria\nMesa;10;1;HOME\nSilla;10;1;HOME\n");
        mvc.perform(post("/api/products/import")).andExpect(jsonPath("$.imported").value(2));
        mvc.perform(post("/api/products/import"))
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

}
