# Boletín 9: Examen final — API REST de TiendaOnline

> **Este ejercicio reúne todo lo visto durante el repaso.** No es un boletín de ejercicios sueltos: es una única aplicación que tienes que construir entera a partir de la documentación de su API. Para resolverla necesitas aplicar, a la vez, los contenidos de los ocho boletines anteriores:
>
> | Boletín | Contenido | Dónde aparece en el examen |
> |---|---|---|
> | 1 | Endpoints (`@RestController`, `@RequestParam`, `@PathVariable`, `@RequestBody`, códigos de estado) | Apartado 5 (todos los endpoints) |
> | 2 | Validaciones (`@Valid`, objetos anidados, `@PathVariable` / `@RequestParam`) | 5.2 a 5.7 |
> | 3 | `@RestControllerAdvice` y `ErrorResponse` | Apartado 6 |
> | 4 | Configuración en YAML con `@ConfigurationProperties`, validación y perfiles | Apartado 3 y 5.1 |
> | 5 | Leer ficheros con NIO | 5.8 y 5.10 |
> | 6 | Leer un CSV línea a línea | 5.8 |
> | 7 | Escribir ficheros con NIO | 5.7, 5.8, 5.9, 5.10 y apartado 7 |
> | 8 | Mappers con MapStruct | Apartado 4 y todos los endpoints de `/api/products` |
>
> Los apuntes del curso (`01-endpoints.md` … `08-mapstruct.md`) son tu material de consulta. En un examen no hay pistas: el enunciado dice **qué** debe hacer la API, no **cómo**.

## Cómo trabajar

1. Abre esta carpeta como proyecto Maven (Java 25). En el `pom.xml` ya están Spring Web, Validation, Lombok y MapStruct (configurados para funcionar juntos). Las entidades usan `@Data`, `@NoArgsConstructor` y `@AllArgsConstructor` de Lombok; en tus clases puedes usar Lombok o `record`, como prefieras.
2. Ya está hecho (**no lo modifiques**): las entidades [Product](src/main/java/com/repaso/examen/domain/entity/Product.java), [Supplier](src/main/java/com/repaso/examen/domain/entity/Supplier.java) y [Category](src/main/java/com/repaso/examen/domain/entity/Category.java), [ExamenApplication](src/main/java/com/repaso/examen/ExamenApplication.java) y el fichero [data/productos.csv](data/productos.csv). Tampoco se tocan las cinco [excepciones](src/main/java/com/repaso/examen/exception) de negocio (`ProductNotFoundException`, `ImportFileNotFoundException`, `OutOfStockException`, `DuplicateProductException` y `CatalogFullException`): ya existen, cada una con su mensaje. Las lanza tu servicio. El repositorio [ProductRepository](src/main/java/com/repaso/examen/repository/ProductRepository.java) también viene hecho: **puedes añadirle métodos nuevos** si los necesitas (por ejemplo, para buscar), pero no cambiar ni quitar los que tiene, porque los tests los usan.
3. Ya existen los DTO (`record`) de [request](src/main/java/com/repaso/examen/domain/dto/request) y [response](src/main/java/com/repaso/examen/domain/dto/response), incluido `ErrorResponse`. Los `Response` **no se tocan**; en los `Request` solo **añades las anotaciones de validación**.
4. El punto de partida de la capa web es [ProductController](src/main/java/com/repaso/examen/controller/ProductController.java): una clase **sin ninguna anotación de Spring**, con un método por endpoint que lanza `UnsupportedOperationException`. Mientras no la conviertas en un controller, ningún endpoint responde (`404`). Anótala, inyecta tu servicio y quita las excepciones; puedes repartirla en varios controllers.
5. La configuración parte de un `record` [AppProperties](src/main/java/com/repaso/examen/config/AppProperties.java) **vacío**, que completas tú entero (apartado 3), y de un [application.yml](src/main/resources/application.yml) ya escrito con los valores del apartado 3.1. Tú creas `AppProperties` con sus campos, la enlazas y registras, le añades las validaciones y escribes el `application-prod.yml` del perfil `prod`.
6. Todo lo demás (servicio, mapper, la lógica de ficheros...) lo creas tú. El manejador de errores parte de un esqueleto: [GlobalHandler](src/main/java/com/repaso/examen/exception/GlobalHandler.java), una clase **sin ninguna anotación de Spring** con un método por cada error del apartado 6 que lanza `UnsupportedOperationException`. Tú le pones las anotaciones y escribes el código de cada método.
7. Arranca con `mvn spring-boot:run` (puerto 8080) y prueba tu API con [requests.http](requests.http).
8. Comprueba tu trabajo con los tests, una clase por endpoint:
   ```
   mvn test                              # todo el examen
   mvn test -Dtest=Endpoint04CreateTest  # solo el POST (5.4)
   ```
   Clases: `Endpoint01InfoTest` … `Endpoint10AuditTest` (apartado 5), `ErroresTest` (6), `ConfiguracionTest` y `ConfiguracionPerfilProdTest` (3) y `ArquitecturaTest` (4). Los tests de endpoints guardan los ficheros en una carpeta temporal: no tocan tus carpetas `exports` ni `logs`. **No modifiques nada de `src/test`.**

> Al empezar, algunos tests de «404» o de «400» pueden pasar sin hacer nada (Spring ya responde 404 a una ruta que no existe). No cuentan: un apartado está hecho cuando pasan **todos** los tests de su clase.

### Reglas

- **Las entidades nunca se exponen.** El cliente envía un `...Request` y recibe un `...Response`. Los DTO se convierten con **MapStruct**, no a mano.
- Usa **solo `java.nio.file`** (`Path`, `Files`) para los ficheros, nunca `java.io.File`. Cierra siempre los streams (`try-with-resources`).
- **Ninguna ruta, límite ni dato de configuración va escrito en el código**: todo sale de `application.yml` mediante `@ConfigurationProperties`.
- Los mensajes de error van **en español** y los escribes tú; no valen los textos por defecto de Spring ni de Jakarta Validation.
- Los nombres de clase de los apartados siguientes son **obligatorios** (te los pedimos para poder corregir). Puedes crear las clases auxiliares que necesites.
- Respeta la **arquitectura en capas** del curso (apartado 4): cada clase va en el paquete que le corresponde y cada capa solo hace su trabajo.

---

## 1. Descripción general

**TiendaOnline** es la API de gestión del catálogo de una tienda. Permite consultar, crear, modificar y borrar productos, vender unidades, importar productos desde un fichero CSV, exportar el catálogo a otro CSV y consultar un registro de auditoría con las operaciones realizadas.

- URL base: `http://localhost:8080`
- Todas las rutas empiezan por `/api`.
- Formato: JSON (`Content-Type: application/json`), salvo los ficheros CSV y de auditoría.
- Sin autenticación.

## 2. Convenciones

### 2.1 Códigos de estado

| Código | Significado |
|---|---|
| `200 OK` | Petición correcta con cuerpo en la respuesta |
| `201 Created` | Recurso creado |
| `204 No Content` | Correcto, sin cuerpo |
| `400 Bad Request` | Datos de entrada incorrectos |
| `404 Not Found` | El recurso o fichero no existe |
| `409 Conflict` | La petición es válida pero choca con el estado actual |
| `500 Internal Server Error` | Fallo inesperado del servidor |

### 2.2 Formato de error

**Todos** los errores (400, 404, 409 y 500) usan el mismo cuerpo, la clase `ErrorResponse`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Error de validación",
  "path": "/api/products",
  "timestamp": "2026-12-27T10:30:00",
  "errors": {
    "name": "El nombre debe tener entre 3 y 50 caracteres",
    "supplier.zipCode": "El código postal debe tener 5 dígitos"
  }
}
```

| Campo | Descripción |
|---|---|
| `status` | Código HTTP numérico |
| `error` | Texto estándar del código (`Bad Request`, `Not Found`, `Conflict`, `Internal Server Error`) |
| `message` | Mensaje para el cliente (ver apartado 6) |
| `path` | Ruta de la petición (`/api/products`) |
| `timestamp` | Fecha y hora del error (`LocalDateTime`) |
| `errors` | Mapa `campo → mensaje`. **Solo** en los errores de validación (400); en el resto vale `null` |

### 2.3 Formatos

- Importes: números decimales (`BigDecimal`), p. ej. `59.90`.
- `createdAt` se devuelve como texto `dd/MM/yyyy` (`15/01/2026`).
- Las categorías son `ELECTRONICS`, `HOME`, `BOOKS` y `CLOTHING`.

---

## 3. Configuración

La aplicación se configura con un único objeto tipado, **`AppProperties`**, enlazado con las claves que empiezan por `app` en `src/main/resources/application.yml`. Debe registrarse automáticamente (`@ConfigurationPropertiesScan` en la clase principal). El `record` `AppProperties` existe pero está **vacío** (`public record AppProperties() {}`): lo completas tú con sus campos. El `application.yml` con los valores por defecto del apartado 3.1 ya existe; el `application-prod.yml` (apartado 3.3) también lo escribes tú.

### 3.1 Valores (perfil por defecto)

Estos son los valores que ya tiene el [application.yml](src/main/resources/application.yml) entregado:

| Clave YAML | Valor |
|---|---|
| `app.name` | `TiendaOnline` |
| `app.max-products` | `10` |
| `app.admin-email` | `admin@tienda.com` |
| `app.allowed-origins` | lista: `http://localhost:3000` y `https://tienda.com` |
| `app.files.import-file` | `data/productos.csv` |
| `app.files.export-dir` | `exports` |
| `app.files.audit-file` | `logs/audit.log` |
| `app.security.token-expiration` | `3600` |
| `app.security.secret` | `s3cr3t` |

Los campos de `AppProperties` los deduces tú del YAML. `AppProperties` debe ser un **`record`**; los bloques `files` y `security` también son records (internos o en su propio fichero, con el nombre de tipo que quieras).

### 3.2 Validación al arrancar

Una configuración incorrecta debe **impedir que la aplicación arranque**:

| Clave | Regla |
|---|---|
| `app.name` | No vacío |
| `app.max-products` | Mínimo 1. **Si no aparece en el YAML, vale 100** |
| `app.admin-email` | Formato de email |
| `app.files` | Obligatorio. Sus tres claves (`import-file`, `export-dir`, `audit-file`) no pueden estar vacías |
| `app.security` | Obligatorio. `token-expiration` positivo y `secret` no vacío |

### 3.3 Perfil `prod`

Con el perfil `prod` activo, en un fichero `application-prod.yml`:

| Clave | Valor |
|---|---|
| `app.name` | `TiendaOnline (prod)` |
| `app.max-products` | `1000` |
| `app.allowed-origins` | solo `https://tienda.com` |
| `app.files.export-dir` | `exports-prod` |
| `app.security.secret` | el valor de la variable de entorno `APP_SECRET`; si no existe, `cambiame` |

El resto de valores se heredan del perfil por defecto.

---

## 4. Arquitectura y modelo de datos

### 4.1 Paquetes

Todo cuelga de `com.repaso.examen`. Ya existen las entidades y el repositorio; el resto de paquetes los creas tú:

```
com.repaso.examen
├── controller          Capa web: recibe la petición y devuelve la respuesta
├── service             Lógica de negocio
├── repository          Acceso a datos (ProductRepository, ya hecho)
├── domain
│   ├── entity          Product, Supplier, Category (ya hechas)
│   └── dto
│       ├── request     Lo que envía el cliente
│       └── response    Lo que recibe el cliente
├── mapper              ProductMapper (MapStruct)
├── config              AppProperties
└── exception           Excepciones de negocio y esqueleto GlobalHandler (ya hechos); tú completas el manejador
```

Qué hace cada capa:

| Capa | Responsabilidad | No debe |
|---|---|---|
| `controller` | Rutas, parámetros, `@Valid`, códigos de estado. Llama al servicio y devuelve DTOs | Contener lógica de negocio, tocar el repositorio ni leer ficheros |
| `service` | Reglas de negocio (duplicados, límite del catálogo, stock), lectura y escritura de ficheros, uso del mapper | Conocer HTTP (`ResponseEntity`, `HttpServletRequest`) |
| `repository` | Guardar y buscar entidades | Tener lógica de negocio |

Las dependencias van siempre en un sentido: `controller` → `service` → `repository`. Las excepciones de negocio (`ProductNotFoundException`...) las lanza el servicio y las convierte en respuesta el `@RestControllerAdvice`. Inyecta las dependencias por constructor.

**El `ProductRepository` devuelve copias, no las entidades almacenadas.** `findAll`, `findById` y `save` entregan objetos independientes: modificar uno (con el mapper, con un `setStock`...) **no cambia** lo que hay guardado. Para que un cambio quede guardado hay que llamar a `save(producto)` con el producto modificado, sin quitarle el `id`: si el `id` es `null` se crea un producto nuevo, y si trae un `id` existente se sustituye el que había. Si necesitas otra operación, añade un método nuevo al repositorio; los existentes no se modifican. Sus métodos actuales son `findAll`, `findById`, `existsByName`, `count`, `save` y `delete`.

### 4.2 Clases a crear

La entidad `Product` ya existe y **nunca** sale por la API. Ya están hechos en el proyecto todos los DTO de la tabla (en los `Request` solo falta añadir las validaciones), las excepciones de negocio y los esqueletos del controller y del manejador de errores; `AppProperties` existe como record vacío. El resto lo creas tú. `ProductMapper` es una interfaz de MapStruct.

| Clase | Paquete | Campos | Uso |
|---|---|---|---|
| `SupplierRequest` | `domain.dto.request` | `name`, `email`, `zipCode` | Proveedor dentro de `ProductRequest` |
| `ProductRequest` | `domain.dto.request` | `name`, `description`, `price`, `stock`, `category`, `supplier` (`SupplierRequest`) | Cuerpo de `POST` y `PUT` |
| `ProductResponse` | `domain.dto.response` | `id`, `name`, `description`, `price`, `stock`, `category` (texto), `supplierName`, `createdAt` (texto `dd/MM/yyyy`) | Detalle de un producto |
| `ProductSummaryResponse` | `domain.dto.response` | `id`, `label`, `price` | Elemento del listado |
| `InfoResponse` | `domain.dto.response` | `name`, `maxProducts`, `adminEmail`, `allowedOrigins` | `GET /api/info` |
| `ImportResponse` | `domain.dto.response` | `imported` (entero), `errors` (lista de textos) | `POST /api/products/import` |
| `ExportResponse` | `domain.dto.response` | `file` (texto), `rows` (entero) | `POST /api/products/export` |
| `ErrorResponse` | `domain.dto.response` | ver apartado 2.2 (ya hecho) | Todos los errores |
| `ProductMapper` | `mapper` | ver apartado 4.3 | Conversión entre entidades y DTOs |
| `AppProperties` | `config` | ver apartado 3 (record vacío, lo completas tú) | Configuración tipada |
| `ProductController` y los demás controllers que necesites | `controller` | — | Endpoints del apartado 5 |
| `ProductService` y los demás servicios que necesites | `service` | — | Lógica de negocio y ficheros |
| `GlobalHandler` (el `@RestControllerAdvice`) | `exception` | — | Apartado 6. Esqueleto hecho, sin anotaciones; las cinco excepciones de negocio ya existen en este paquete |

### 4.3 El mapper `ProductMapper`

Un único mapper de MapStruct, bean de Spring, que debe cubrir:

| Método (nombres libres) | Reglas |
|---|---|
| `ProductRequest` → `Product` | `id` y `internalCost` **se ignoran** (quedan `null`). `createdAt` = fecha y hora actuales. El proveedor anidado se mapea |
| `Product` → `ProductResponse` | `supplierName` sale de `supplier.name`. `category` como texto. `createdAt` con formato `dd/MM/yyyy`. **No** aparece `internalCost` |
| `Product` → `ProductSummaryResponse` | `label` = `name` + `" ["` + `category` + `"]"` (p. ej. `Portátil 14" [ELECTRONICS]`) |
| `ProductRequest` + `Product` existente (`PUT`) | Copia los campos del request sobre la entidad. **Nunca** cambia `id`, `createdAt` ni `internalCost` |

---

## 5. Endpoints

Resumen:

| # | Método y ruta | Descripción | Éxito |
|---|---|---|---|
| 5.1 | `GET /api/info` | Datos de configuración públicos | `200` |
| 5.2 | `GET /api/products` | Listado con filtros | `200` |
| 5.3 | `GET /api/products/{id}` | Detalle de un producto | `200` |
| 5.4 | `POST /api/products` | Crear un producto | `201` |
| 5.5 | `PUT /api/products/{id}` | Reemplazar un producto | `200` |
| 5.6 | `DELETE /api/products/{id}` | Borrar un producto | `204` |
| 5.7 | `POST /api/products/{id}/sell` | Vender unidades | `200` |
| 5.8 | `POST /api/products/import` | Importar desde CSV | `200` |
| 5.9 | `POST /api/products/export` | Exportar a CSV | `200` |
| 5.10 | `GET /api/audit` | Consultar el registro de auditoría | `200` |

En **todos** los endpoints con `{id}`, el id debe ser **positivo** (mayor que 0); si no, `400`.

---

### 5.1 `GET /api/info`

Devuelve datos de la configuración. **No** debe aparecer nada de `security` ni de `files`.

**Respuesta `200`** (`InfoResponse`):

```json
{
  "name": "TiendaOnline",
  "maxProducts": 10,
  "adminEmail": "admin@tienda.com",
  "allowedOrigins": ["http://localhost:3000", "https://tienda.com"]
}
```

---

### 5.2 `GET /api/products`

Lista los productos **en orden de id**.

**Parámetros de consulta** (todos opcionales y combinables):

| Parámetro | Tipo | Descripción |
|---|---|---|
| `category` | `Category` | Solo productos de esa categoría |
| `name` | texto | Solo productos cuyo nombre **contenga** el texto, sin distinguir mayúsculas |
| `maxPrice` | decimal | Solo productos con precio **menor o igual** |
| `limit` | entero | Máximo de productos a devolver. Mínimo `1`. Por defecto `10` |

**Respuestas**

| Código | Cuándo |
|---|---|
| `200` | Array de `ProductSummaryResponse` (vacío si no hay resultados) |
| `400` | `limit` menor que 1, o `category` / `maxPrice` / `limit` con un valor de tipo incorrecto |

Ejemplo: `GET /api/products?category=ELECTRONICS&maxPrice=100`

```json
[
  { "id": 5, "label": "Altavoz inteligente [ELECTRONICS]", "price": 59.00 }
]
```

---

### 5.3 `GET /api/products/{id}`

**Respuestas**

| Código | Cuándo |
|---|---|
| `200` | `ProductResponse` del producto |
| `400` | `id` no positivo, o no numérico (`/api/products/abc`) |
| `404` | No existe un producto con ese id |

```json
{
  "id": 1,
  "name": "Portátil 14\"",
  "description": "Ultraligero, 16 GB de RAM",
  "price": 799.00,
  "stock": 8,
  "category": "ELECTRONICS",
  "supplierName": "TecnoMayor",
  "createdAt": "15/01/2026"
}
```

---

### 5.4 `POST /api/products`

Crea un producto. Cuerpo: `ProductRequest`.

```json
{
  "name": "Teclado mecánico",
  "description": "Switches rojos, formato 75 %",
  "price": 59.90,
  "stock": 20,
  "category": "ELECTRONICS",
  "supplier": { "name": "TecnoMayor", "email": "ventas@tecnomayor.com", "zipCode": "28001" }
}
```

**Validación del cuerpo**

| Campo | Regla |
|---|---|
| `name` | Obligatorio (ni vacío ni solo espacios). Entre 3 y 50 caracteres |
| `description` | Opcional. Máximo 200 caracteres |
| `price` | Obligatorio y mayor que 0 |
| `stock` | Obligatorio y mayor o igual que 0 |
| `category` | Obligatoria. Un valor que no sea una categoría válida es un `400` |
| `supplier` | Obligatorio. Se validan también sus campos: |
| `supplier.name` | Obligatorio |
| `supplier.email` | Obligatorio y con formato de email |
| `supplier.zipCode` | Exactamente 5 dígitos |

**Lógica**

- Si ya hay un producto con ese nombre (sin distinguir mayúsculas) → `409`.
- Si el catálogo ya tiene `app.max-products` productos → `409`.
- Se guarda con el `ProductRepository`, y se añade una línea `CREATE` al registro de auditoría (apartado 7).

**Respuestas**

| Código | Cuándo |
|---|---|
| `201` | `ProductResponse` del producto creado (con su `id`) |
| `400` | Validación fallida, JSON mal formado o valor de tipo incorrecto |
| `409` | Nombre duplicado o catálogo lleno |

---

### 5.5 `PUT /api/products/{id}`

Sustituye los datos de un producto existente. Cuerpo: `ProductRequest`, con **las mismas validaciones** que el `POST`. No cambia `id`, `createdAt` ni `internalCost`. No se comprueba el nombre duplicado ni el límite del catálogo. No se registra en la auditoría.

| Código | Cuándo |
|---|---|
| `200` | `ProductResponse` actualizado |
| `400` | `id` no válido, validación fallida o JSON ilegible |
| `404` | El producto no existe |

---

### 5.6 `DELETE /api/products/{id}`

Borra el producto y añade una línea `DELETE` a la auditoría.

| Código | Cuándo |
|---|---|
| `204` | Borrado (sin cuerpo) |
| `400` | `id` no válido |
| `404` | El producto no existe |

---

### 5.7 `POST /api/products/{id}/sell`

Vende unidades de un producto: **resta** esas unidades de su `stock`.

**Parámetros de consulta**

| Parámetro | Tipo | Descripción |
|---|---|---|
| `units` | entero | Unidades a vender. Mínimo `1`. Por defecto `1` |

**Lógica**

- Si hay menos unidades en stock de las pedidas → `409` y el stock **no cambia**.
- Si se vende, se añade una línea `SELL` a la auditoría.

| Código | Cuándo |
|---|---|
| `200` | `ProductResponse` con el stock ya descontado |
| `400` | `id` no válido, `units` menor que 1 o no numérico |
| `404` | El producto no existe |
| `409` | Stock insuficiente |

---

### 5.8 `POST /api/products/import`

Lee el fichero `app.files.import-file` y crea un producto por cada línea correcta. No recibe cuerpo.

**Formato del fichero** (UTF-8, separador `;`):

```
nombre;precio;stock;categoria
Auriculares Bluetooth;39.90;25;ELECTRONICS
Lámpara de mesa;24.50;10;HOME
```

- La primera línea es la cabecera y se salta. Las líneas vacías o en blanco se ignoran.
- Se quitan los espacios sobrantes de cada campo.
- Cada producto importado lleva como proveedor `Importado` (sin email ni código postal) y se guarda con las mismas reglas de la creación (descripción vacía, `createdAt` actual, `internalCost` a `null`).
- La categoría se acepta en mayúsculas o minúsculas (`books` vale).

**Una línea es incorrecta** si:

- No tiene exactamente 4 campos (ojo con un último campo vacío: `Pablo;12.5;3;` tiene 4).
- El precio no es un número o no es mayor que 0.
- El stock no es un entero o es negativo.
- La categoría no existe.
- Ya existe un producto con ese nombre (incluidos los importados antes en este mismo fichero).
- El catálogo ya está lleno (`app.max-products`).

Una línea incorrecta **no detiene** la importación: se guarda **tal cual** en `errors` y se sigue con la siguiente. Cada producto importado añade una línea `CREATE` a la auditoría.

**Respuestas**

| Código | Cuándo |
|---|---|
| `200` | `ImportResponse` |
| `404` | El fichero de importación no existe |

Con el catálogo inicial (5 productos) y `data/productos.csv` tal y como se entrega:

```json
{
  "imported": 5,
  "errors": [
    "Cafetera;89.00;abc;HOME",
    "Teclado mecánico;59.90;12",
    "Patinete;120.00;5;SPORTS",
    "Ratón inalámbrico;-5;10;ELECTRONICS",
    "Auriculares Bluetooth;39.90;25;ELECTRONICS"
  ]
}
```

---

### 5.9 `POST /api/products/export`

Escribe todo el catálogo, en orden de id, en `<app.files.export-dir>/productos.csv`. No recibe cuerpo.

**Formato del fichero** (**ISO-8859-1**, separador `;`):

```
id;nombre;precio;stock;categoria;proveedor
1;Portátil 14";799.00;8;ELECTRONICS;TecnoMayor
2;Silla de oficina;129.90;15;HOME;Muebles Norte
```

- Primera línea: la cabecera. Después, una línea por producto (la descripción y el coste interno **no** se exportan). Con el catálogo vacío, solo la cabecera.
- Si la carpeta de exportación no existe (ni sus padres), se **crea**.
- Si ya había un `productos.csv` de una exportación anterior, antes de escribir se **mueve** a `<export-dir>/backup/productos.csv`, sustituyendo el respaldo que hubiera. (Así, tras dos exportaciones hay dos ficheros.)

**Respuesta `200`** (`ExportResponse`): `file` es la ruta del fichero escrito y `rows` el número de productos exportados (sin contar la cabecera).

```json
{ "file": "exports/productos.csv", "rows": 5 }
```

---

### 5.10 `GET /api/audit`

Devuelve las últimas líneas del registro de auditoría `app.files.audit-file`.

**El registro** es el fichero `app.files.audit-file`. Qué se escribe en él, y con qué formato exacto, se define en el **apartado 7**; aquí solo se **lee**: cada elemento del array es una línea del fichero, tal cual está escrita.

**Parámetros de consulta**

| Parámetro | Tipo | Descripción |
|---|---|---|
| `last` | entero | Cuántas líneas devolver, contando desde el final. Mínimo `1`. Por defecto `5` |

**Respuestas**

| Código | Cuándo |
|---|---|
| `200` | Array de textos con las últimas `last` líneas, **en su orden original** (de la más antigua a la más reciente). Si el fichero tiene menos líneas, todas; si no existe, `[]` |
| `400` | `last` menor que 1 o no numérico |

---

## 6. Errores

Todos los errores se devuelven con el `ErrorResponse` del apartado 2.2. Estos son los que debe gestionar la API, **de forma centralizada** (un único `@RestControllerAdvice`; los controllers no construyen respuestas de error):

| Situación | Código | `message` |
|---|---|---|
| Producto no encontrado (`ProductNotFoundException`) | `404` | `Producto <id> no encontrado` |
| Fichero de importación inexistente (`ImportFileNotFoundException`) | `404` | `No existe el fichero de importación: <ruta>` |
| Stock insuficiente (`OutOfStockException`) | `409` | `Stock insuficiente de '<nombre>': hay <stock> y se piden <units>` |
| Nombre de producto duplicado (`DuplicateProductException`) | `409` | `Ya existe un producto con el nombre '<nombre>'` |
| Catálogo lleno (`CatalogFullException`) | `409` | `El catálogo está lleno (máximo <max> productos)` |
| Validación del `@RequestBody` fallida | `400` | `Error de validación`, con `errors` por campo |
| Validación de `@PathVariable` / `@RequestParam` fallida | `400` | `Error de validación`, con `errors`: `nombre del parámetro → mensaje` |
| JSON mal formado o con un valor de tipo incorrecto (`"price": "caro"`, categoría inexistente) | `400` | `El cuerpo de la petición no es válido` |
| Parámetro o variable de ruta con tipo incorrecto (`/api/products/abc`, `?limit=muchos`) | `400` | `El parámetro '<nombre>' tiene un valor no válido` |
| Cualquier otra excepción | `500` | `Error interno del servidor` |

Condiciones:

- Las cinco excepciones de la tabla con nombre entre paréntesis **ya están hechas** (paquete `exception`) y su mensaje ya es el de la tabla: solo tienes que usar `ex.getMessage()`. Lo que completas tú es [GlobalHandler](src/main/java/com/repaso/examen/exception/GlobalHandler.java): anotarlo y escribir sus métodos.
- El `500` **nunca** incluye el mensaje de la excepción original: el cliente no ve detalles internos. La excepción completa se **registra en el log** (`Logger`).
- El handler genérico no puede ocultar a los demás: cada excepción de la tabla mantiene su código.

---

## 7. Formato del registro de auditoría

El registro de auditoría es un fichero de texto en la ruta `app.files.audit-file`. Lo escriben las operaciones indicadas más abajo y lo lee `GET /api/audit` (apartado 5.10). **Los tests comprueban este formato carácter a carácter**: sigue exactamente lo que se describe aquí.

### 7.1 Una línea por operación

Cada operación añade **una línea** con **cuatro campos separados por ` | `** (espacio, barra vertical, espacio):

```
<fecha-hora> | <ACCIÓN> | <id> | <nombre>
```

| Campo | Contenido |
|---|---|
| `<fecha-hora>` | Momento de la operación: `LocalDateTime.now()` en formato ISO-8601 con una `T` entre fecha y hora, como lo devuelve su `toString()`: `2026-12-27T10:15:30.123`. Los segundos y los decimales pueden faltar si valen 0 (`2026-12-27T10:15`), y la fracción de segundo puede tener 1 a 9 cifras |
| `<ACCIÓN>` | Exactamente `CREATE`, `SELL` o `DELETE`, en mayúsculas |
| `<id>` | El `id` del producto afectado, como número, sin ceros ni espacios añadidos |
| `<nombre>` | El `name` del producto afectado, tal cual, sin comillas ni recortes |

Ejemplos de un fichero correcto:

```
2026-12-27T10:15:30.123 | CREATE | 6 | Teclado mecánico
2026-12-27T10:16:02.481 | SELL | 1 | Portátil 14"
2026-12-27T10:17:45.007 | DELETE | 3 | El Quijote
```

Todo el contenido de una línea se ajusta a esta expresión regular:

```
^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d+)?)? \| (CREATE|SELL|DELETE) \| \d+ \| .+$
```

Sin espacios al principio ni al final de la línea, ni más separadores de los tres indicados, ni campos extra.

### 7.2 Qué operaciones se registran

| Operación | Acción | `id` y `nombre` |
|---|---|---|
| `POST /api/products` (5.4) | `CREATE` | Los del producto creado (con su `id` nuevo) |
| Cada producto creado por `POST /api/products/import` (5.8) | `CREATE` | Los del producto importado, **en el orden del fichero** |
| `POST /api/products/{id}/sell` (5.7) | `SELL` | Los del producto vendido |
| `DELETE /api/products/{id}` (5.6) | `DELETE` | Los del producto borrado (el `id` y el `nombre` que tenía) |

**No** se registra nada en: `GET`, `PUT`, la exportación, una venta rechazada por falta de stock, un borrado de un producto que no existe, una línea del CSV rechazada ni ninguna petición que acabe en error (`4xx` o `5xx`).

### 7.3 Cómo se escribe el fichero

- Codificación **UTF-8**.
- Cada línea termina con un salto de línea (`System.lineSeparator()`), incluida la última: el fichero acaba siempre en salto de línea y no hay líneas en blanco entre registros.
- Se **añade al final**: nunca se borra ni se reescribe lo anterior.
- Si el fichero no existe, se **crea** con la primera línea; si falta su carpeta (`logs/`), también se crea.
- Se registra **cuando la operación ya se ha realizado** con éxito, nunca antes.

### 7.4 Cómo se lee (`GET /api/audit`)

Devuelve las últimas `last` líneas **sin modificarlas** (sin recortar ni reformatear), en el mismo orden en que están en el fichero. No se interpreta su contenido.

---

## 8. Evaluación

Puntuación sobre 10. La aplicación debe **compilar y arrancar**: si no arranca, la nota es 0.

| Bloque | Qué se valora | Puntos |
|---|---|---|
| Endpoints | Rutas, métodos, parámetros, códigos de estado y cuerpos de los apartados 5.1 a 5.7 | 1,5 |
| Validaciones | Cuerpo (`POST` y `PUT`), objeto anidado `supplier`, `id`, `limit`, `units` y `last` | 1,5 |
| Errores | `@RestControllerAdvice` completo del apartado 6 y `500` sin filtrar detalles | 1,5 |
| Configuración | `AppProperties`, validación al arrancar, `application-prod.yml`, y que ninguna ruta o límite esté en el código | 1,5 |
| MapStruct | `ProductMapper` con todas las reglas del apartado 4.3 y ninguna conversión manual de DTO | 1,5 |
| Ficheros | Importación (5.8), exportación (5.9) y auditoría (5.7, 5.10 y apartado 7) con NIO | 1,5 |
| Arquitectura | Paquetes del apartado 4.1, responsabilidad de cada capa y DTOs separados en `request` y `response` | 1,0 |

Se descuenta si:

- Se expone la entidad `Product` o el campo `internalCost` en alguna respuesta.
- Se usa `java.io.File` o se deja un stream sin cerrar.
- Se escribe una ruta, un límite o un dato de configuración directamente en el código.
- Hay lógica de negocio o acceso a ficheros en el controller, o el service depende de clases de HTTP.
- Se modifican `Product`, `Supplier` o `Category`, o se cambia o quita algún método ya existente de `ProductRepository` (añadirle métodos nuevos sí está permitido).

> Orden de trabajo recomendado: configuración → DTOs y mapper → endpoints de lectura → creación y modificación → errores y validaciones → ficheros. Prueba cada paso con `requests.http` antes de seguir.
