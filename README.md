# 09 - practica-completa-examen (boletín final)

Examen final del módulo de Acceso a Datos: una API REST completa (**TiendaOnline**) que reúne todo lo visto en los boletines 1 a 8.

El enunciado, escrito como la documentación de la API, está en **[BOLETIN.md](BOLETIN.md)**.

Spring Boot 3.5 · Java 25 · Maven.

## Probar tu trabajo

```
mvn spring-boot:run
```

Arranca en el puerto 8080. [requests.http](requests.http) contiene una petición de ejemplo por cada endpoint (extensión REST Client de VS Code o cliente HTTP de IntelliJ).

## Tests

```
mvn test                              # todo el examen
mvn test -Dtest=Endpoint04CreateTest  # solo un apartado
```

Hay una clase de test por endpoint (`Endpoint01InfoTest` … `Endpoint10AuditTest`) y otras para los errores, la configuración y la arquitectura. No modifiques nada de `src/test`. Una vez resuelto, deben pasar todos. Además, no modifiques `Product`, `Supplier`, `Category` ni `ProductRepository`.
