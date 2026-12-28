package com.repaso.examen.exception;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.repaso.examen.domain.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

/**
 * ESQUELETO DEL MANEJADOR DE ERRORES (apartado 6). Es una clase Java normal, SIN ninguna anotación
 * de Spring: ahora mismo no gestiona ningún error, así que las excepciones salen como las trata
 * Spring por defecto.
 *
 * Tu trabajo:
 *  - anotar la clase para que sea el manejador centralizado de la API,
 *  - anotar cada método para que gestione su excepción y responda con el código de estado indicado,
 *  - construir el ErrorResponse (status, error, message, path, timestamp y, solo en validación, errors),
 *  - sustituir el UnsupportedOperationException por tu código.
 *
 * Hay un método por cada fila de la tabla del apartado 6. Puedes cambiar los tipos de retorno (por
 * ejemplo, devolver ResponseEntity), unir métodos que respondan igual o añadir los que necesites.
 * Las cinco excepciones de negocio ya existen en este paquete y su mensaje ya es el correcto.
 */
public class GlobalHandler {

    /** ProductNotFoundException -> 404, message = el de la excepción. */
    public ErrorResponse productNotFound(ProductNotFoundException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** ImportFileNotFoundException -> 404, message = el de la excepción. */
    public ErrorResponse importFileNotFound(ImportFileNotFoundException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** OutOfStockException -> 409, message = el de la excepción. */
    public ErrorResponse outOfStock(OutOfStockException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** DuplicateProductException -> 409, message = el de la excepción. */
    public ErrorResponse duplicateProduct(DuplicateProductException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** CatalogFullException -> 409, message = el de la excepción. */
    public ErrorResponse catalogFull(CatalogFullException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Validación del @RequestBody -> 400, message "Error de validación" y errors con un mensaje por
     * campo (clave = nombre del campo, p. ej. "name" o "supplier.zipCode").
     */
    public ErrorResponse invalidBody(MethodArgumentNotValidException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Validación de @PathVariable / @RequestParam -> 400, message "Error de validación" y errors con
     * "nombre del parámetro" -> mensaje.
     */
    public ErrorResponse invalidParams(ConstraintViolationException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** JSON mal formado o con un valor de tipo incorrecto -> 400, message "El cuerpo de la petición no es válido". */
    public ErrorResponse unreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Parámetro o variable de ruta con tipo incorrecto -> 400, message "El parámetro '<nombre>' tiene un valor no válido". */
    public ErrorResponse typeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Cualquier otra excepción -> 500, message "Error interno del servidor" (sin el mensaje de la
     * excepción). Registra la excepción completa en el log.
     */
    public ErrorResponse unexpected(Exception ex, HttpServletRequest request) {
        throw new UnsupportedOperationException("TODO");
    }
}
