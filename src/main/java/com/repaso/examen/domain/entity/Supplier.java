package com.repaso.examen.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Proveedor de un producto (objeto anidado de la entidad). YA ESTÁ HECHO. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Supplier {
    private String name;
    private String email;
    private String zipCode;
}
