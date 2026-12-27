package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

@DisplayName("5.4 POST /api/products")
class Endpoint04CreateTest extends BaseWebTest {

    private ResultActions crear(String cuerpo) throws Exception {
        return mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @Test
    @DisplayName("Producto válido -> 201 con el ProductResponse (id 6, fecha de hoy, proveedor aplanado)")
    void valido() throws Exception {
        String hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        crear(json("\"Teclado mecánico\"", "59.90", "20", "\"ELECTRONICS\"",
                "{\"name\":\"TecnoMayor\",\"email\":\"ventas@tecnomayor.com\",\"zipCode\":\"28001\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.name").value("Teclado mecánico"))
                .andExpect(jsonPath("$.description").value("Una descripción"))
                .andExpect(jsonPath("$.price").value(59.90))
                .andExpect(jsonPath("$.stock").value(20))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.supplierName").value("TecnoMayor"))
                .andExpect(jsonPath("$.createdAt").value(hoy))
                .andExpect(jsonPath("$.internalCost").doesNotExist());
    }

    @Test
    @DisplayName("El producto queda guardado: se puede leer con GET y sin coste interno")
    void quedaGuardado() throws Exception {
        crear(productoJson("Ratón")).andExpect(status().isCreated());
        mvc.perform(get("/api/products/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ratón"));
        assertThat(repository.findById(6).orElseThrow().getInternalCost()).isNull();
    }

    @Test
    @DisplayName("description es opcional")
    void sinDescripcion() throws Exception {
        crear("{\"name\":\"Sin descripción\",\"price\":5,\"stock\":0,\"category\":\"BOOKS\",\"supplier\":"
                + proveedorJson() + "}").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Añade una línea CREATE a la auditoría")
    void auditoriaCreate() throws Exception {
        crear(productoJson("Teclado")).andExpect(status().isCreated());
        assertThat(auditoria()).hasSize(1);
        assertThat(auditoria().get(0)).matches(patronAuditoria("CREATE", 6, "Teclado"));
    }

    @Test
    @DisplayName("Todo mal -> 400 con un mensaje por campo, incluido supplier.zipCode")
    void variosErrores() throws Exception {
        comprobarError(crear(json("\"A\"", "-3", "null", "\"HOME\"",
                "{\"name\":\"\",\"email\":\"no-es-un-email\",\"zipCode\":\"12\"}")),
                400, "Bad Request", "Error de validación", "/api/products")
                .andExpect(jsonPath("$.errors.name").isNotEmpty())
                .andExpect(jsonPath("$.errors.price").isNotEmpty())
                .andExpect(jsonPath("$.errors.stock").isNotEmpty())
                .andExpect(jsonPath("$.errors['supplier.name']").isNotEmpty())
                .andExpect(jsonPath("$.errors['supplier.email']").isNotEmpty())
                .andExpect(jsonPath("$.errors['supplier.zipCode']").isNotEmpty());
    }

    @Test
    @DisplayName("Solo aparecen los campos que fallan")
    void soloLosQueFallan() throws Exception {
        crear(json("\"Monitor\"", "0", "3", "\"HOME\"", proveedorJson()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").isNotEmpty())
                .andExpect(jsonPath("$.errors.name").doesNotExist())
                .andExpect(jsonPath("$.errors.stock").doesNotExist())
                .andExpect(jsonPath("$.errors['supplier.zipCode']").doesNotExist());
    }

    @Test
    @DisplayName("Nombre solo con espacios o de más de 50 caracteres -> 400 en name")
    void nombreInvalido() throws Exception {
        crear(json("\"   \"", "10", "1", "\"HOME\"", proveedorJson()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").isNotEmpty());
        crear(json("\"" + "x".repeat(51) + "\"", "10", "1", "\"HOME\"", proveedorJson()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").isNotEmpty());
        crear(json("\"Abc\"", "10", "1", "\"HOME\"", proveedorJson())).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("description de más de 200 caracteres -> 400")
    void descripcionLarga() throws Exception {
        crear("{\"name\":\"Largo\",\"description\":\"" + "d".repeat(201)
                + "\",\"price\":5,\"stock\":1,\"category\":\"HOME\",\"supplier\":" + proveedorJson() + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").isNotEmpty());
    }

    @Test
    @DisplayName("stock negativo -> 400; stock 0 es válido")
    void stock() throws Exception {
        crear(json("\"Negativo\"", "10", "-1", "\"HOME\"", proveedorJson()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.stock").isNotEmpty());
        crear(json("\"Agotado\"", "10", "0", "\"HOME\"", proveedorJson())).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("price y category obligatorios")
    void obligatorios() throws Exception {
        crear("{\"name\":\"Falta\",\"stock\":1,\"supplier\":" + proveedorJson() + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").isNotEmpty())
                .andExpect(jsonPath("$.errors.category").isNotEmpty());
    }

    @Test
    @DisplayName("supplier es obligatorio")
    void proveedorObligatorio() throws Exception {
        crear("{\"name\":\"Sin proveedor\",\"price\":5,\"stock\":1,\"category\":\"HOME\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.supplier").isNotEmpty());
    }

    @Test
    @DisplayName("supplier.zipCode: exactamente 5 dígitos")
    void codigoPostal() throws Exception {
        for (String zip : new String[] {"1234", "123456", "12a45"}) {
            crear(json("\"Zip\"", "10", "1", "\"HOME\"",
                    "{\"name\":\"P\",\"email\":\"p@mail.com\",\"zipCode\":\"" + zip + "\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors['supplier.zipCode']").isNotEmpty());
        }
    }

    @Test
    @DisplayName("Los mensajes están en español: no son los de por defecto")
    void mensajesPropios() throws Exception {
        String respuesta = crear(json("\"A\"", "-3", "1", "\"HOME\"", proveedorJson()))
                .andReturn().getResponse().getContentAsString();
        assertThat(respuesta).doesNotContain("must be").doesNotContain("size must");
    }

    @Test
    @DisplayName("JSON mal formado -> 400 con mensaje propio")
    void jsonRoto() throws Exception {
        comprobarError(crear("{ \"name\": \"Roto\", "),
                400, "Bad Request", "El cuerpo de la petición no es válido", "/api/products");
    }

    @Test
    @DisplayName("Tipo incorrecto en el body (\"price\": \"caro\") -> 400")
    void tipoIncorrecto() throws Exception {
        comprobarError(crear(json("\"Caro\"", "\"caro\"", "1", "\"HOME\"", proveedorJson())),
                400, "Bad Request", "El cuerpo de la petición no es válido", "/api/products");
    }

    @Test
    @DisplayName("Categoría inexistente -> 400 con el mismo mensaje")
    void categoriaInexistente() throws Exception {
        comprobarError(crear(json("\"Juguete\"", "10", "1", "\"TOYS\"", proveedorJson())),
                400, "Bad Request", "El cuerpo de la petición no es válido", "/api/products");
    }

    @Test
    @DisplayName("Nombre duplicado -> 409")
    void duplicado() throws Exception {
        comprobarError(crear(productoJson("Silla de oficina")),
                409, "Conflict", "Ya existe un producto con el nombre 'Silla de oficina'", "/api/products");
    }

    @Test
    @DisplayName("El nombre duplicado no distingue mayúsculas")
    void duplicadoSinMayusculas() throws Exception {
        crear(productoJson("SILLA DE OFICINA")).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Catálogo lleno (10 productos) -> 409 y no se guarda")
    void catalogoLleno() throws Exception {
        for (int i = 1; i <= 5; i++) {
            crear(productoJson("Nuevo " + i)).andExpect(status().isCreated());
        }
        comprobarError(crear(productoJson("Nuevo 6")),
                409, "Conflict", "El catálogo está lleno (máximo 10 productos)", "/api/products");
        assertThat(repository.count()).isEqualTo(10);
    }
}
