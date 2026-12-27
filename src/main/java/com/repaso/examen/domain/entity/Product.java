package com.repaso.examen.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad. YA ESTÁ HECHA. Nunca se expone en la API.
 * {@code internalCost} es un dato interno: no debe salir por ningún endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private Category category;
    private Supplier supplier;
    private BigDecimal internalCost;
    private LocalDateTime createdAt;
}
