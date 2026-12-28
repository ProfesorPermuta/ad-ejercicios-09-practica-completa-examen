package com.repaso.examen.exception;

import java.nio.file.Path;

/**
 * No existe el fichero de importación. YA ESTÁ HECHA.
 * Su mensaje es {@code No existe el fichero de importación: <ruta>}.
 */
public class ImportFileNotFoundException extends RuntimeException {
    public ImportFileNotFoundException(Path ruta) {
        super("No existe el fichero de importación: " + ruta);
    }
}
