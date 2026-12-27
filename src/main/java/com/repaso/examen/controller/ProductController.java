package com.repaso.examen.controller;

import java.math.BigDecimal;
import java.util.List;

import com.repaso.examen.domain.dto.request.ProductPatchRequest;
import com.repaso.examen.domain.dto.request.ProductRequest;
import com.repaso.examen.domain.dto.response.ExportResponse;
import com.repaso.examen.domain.dto.response.ImportResponse;
import com.repaso.examen.domain.dto.response.InfoResponse;
import com.repaso.examen.domain.dto.response.ProductResponse;
import com.repaso.examen.domain.dto.response.ProductSummaryResponse;
import com.repaso.examen.domain.entity.Category;

/**
 * ESQUELETO DEL CONTROLLER. Es una clase Java normal, SIN ninguna anotación de Spring:
 * ahora mismo no es un bean ni expone ninguna ruta, así que todos los endpoints dan 404.
 *
 * Tu trabajo es convertirla en la capa web de la API del enunciado (apartado 5):
 *  - anotar la clase y cada método (rutas, métodos HTTP, códigos de estado),
 *  - anotar los parámetros (@PathVariable, @RequestParam con su valor por defecto, @RequestBody, @Valid...),
 *  - inyectar el servicio por constructor y delegar en él (nada de lógica aquí).
 *
 * Cada método indica la ruta del enunciado a la que corresponde. Puedes cambiar los
 * tipos de los parámetros y de retorno si lo necesitas (por ejemplo, devolver ResponseEntity),
 * y repartir los métodos en varios controllers. Cuando lo hagas, borra el
 * UnsupportedOperationException.
 */
public class ProductController {

    /** GET /api/info (5.1) */
    public InfoResponse info() {
        throw new UnsupportedOperationException("TODO");
    }

    /** GET /api/products (5.2): category, name, maxPrice y limit son parámetros de consulta opcionales. */
    public List<ProductSummaryResponse> list(Category category, String name, BigDecimal maxPrice, Integer limit) {
        throw new UnsupportedOperationException("TODO");
    }

    /** GET /api/products/{id} (5.3) */
    public ProductResponse get(Long id) {
        throw new UnsupportedOperationException("TODO");
    }

    /** POST /api/products (5.4) */
    public ProductResponse create(ProductRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** PUT /api/products/{id} (5.5) */
    public ProductResponse replace(Long id, ProductRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** PATCH /api/products/{id} (5.6) */
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** DELETE /api/products/{id} (5.7) */
    public void delete(Long id) {
        throw new UnsupportedOperationException("TODO");
    }

    /** POST /api/products/{id}/sell (5.8): units es un parámetro de consulta. */
    public ProductResponse sell(Long id, Integer units) {
        throw new UnsupportedOperationException("TODO");
    }

    /** POST /api/products/import (5.9) */
    public ImportResponse importProducts() {
        throw new UnsupportedOperationException("TODO");
    }

    /** POST /api/products/export (5.10) */
    public ExportResponse exportProducts() {
        throw new UnsupportedOperationException("TODO");
    }

    /** GET /api/audit (5.11): last es un parámetro de consulta. */
    public List<String> audit(Integer last) {
        throw new UnsupportedOperationException("TODO");
    }
}
