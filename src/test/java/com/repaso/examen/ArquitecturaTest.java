package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.repaso.examen.repository.ProductRepository;

/** Apartado 4: paquetes, capas y reparto de responsabilidades. */
@DisplayName("Apartado 4: arquitectura en capas")
class ArquitecturaTest {

    private static final String BASE = "com.repaso.examen";

    private static Class<?> clase(String nombreCompleto) {
        try {
            return Class.forName(nombreCompleto);
        } catch (ClassNotFoundException e) {
            throw new AssertionError("Falta la clase " + nombreCompleto, e);
        }
    }

    private static List<Class<?>> componentesDe(String paquete) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                return true;
            }
        };
        scanner.addIncludeFilter(new AnnotationTypeFilter(Component.class));
        Set<org.springframework.beans.factory.config.BeanDefinition> encontrados =
                scanner.findCandidateComponents(BASE + "." + paquete);
        List<Class<?>> clases = new ArrayList<>();
        encontrados.forEach(bd -> clases.add(clase(bd.getBeanClassName())));
        return clases;
    }

    @Test
    @DisplayName("Los DTO de entrada están en domain.dto.request")
    void dtoRequest() {
        for (String n : List.of("SupplierRequest", "ProductRequest", "ProductPatchRequest")) {
            clase(BASE + ".domain.dto.request." + n);
        }
    }

    @Test
    @DisplayName("Los DTO de salida (incluido ErrorResponse) están en domain.dto.response")
    void dtoResponse() {
        for (String n : List.of("ProductResponse", "ProductSummaryResponse", "InfoResponse", "ImportResponse",
                "ExportResponse", "ErrorResponse")) {
            clase(BASE + ".domain.dto.response." + n);
        }
    }

    @Test
    @DisplayName("Las excepciones propias están en el paquete exception")
    void excepciones() {
        for (String n : List.of("ProductNotFoundException", "ImportFileNotFoundException", "OutOfStockException",
                "DuplicateProductException", "CatalogFullException")) {
            assertThat(RuntimeException.class).isAssignableFrom(clase(BASE + ".exception." + n));
        }
    }

    @Test
    @DisplayName("Hay un @RestControllerAdvice en el paquete exception")
    void controllerAdvice() {
        assertThat(componentesDe("exception"))
                .anyMatch(c -> AnnotatedElementUtils.hasAnnotation(c, RestControllerAdvice.class));
    }

    @Test
    @DisplayName("AppProperties está en config y es un @ConfigurationProperties")
    void appProperties() {
        assertThat(clase(BASE + ".config.AppProperties").isAnnotationPresent(ConfigurationProperties.class)).isTrue();
    }

    @Test
    @DisplayName("ProductService está en service y es un @Service")
    void servicio() {
        assertThat(clase(BASE + ".service.ProductService").isAnnotationPresent(Service.class)).isTrue();
    }

    @Test
    @DisplayName("ProductMapper es una interfaz de MapStruct para Spring (existe ProductMapperImpl, un @Component)")
    void mapper() {
        assertThat(clase(BASE + ".mapper.ProductMapper").isInterface()).isTrue();
        Class<?> impl = clase(BASE + ".mapper.ProductMapperImpl");
        assertThat(impl.isAnnotationPresent(Component.class)).isTrue();
    }

    @Test
    @DisplayName("Los controllers están en el paquete controller y son @RestController / @Controller")
    void controllers() {
        List<Class<?>> controllers = componentesDe("controller");
        assertThat(controllers).isNotEmpty()
                .allMatch(c -> AnnotatedElementUtils.hasAnnotation(c, Controller.class));
    }

    @Test
    @DisplayName("Los controllers no usan el repositorio ni Path/Files: eso es del service")
    void controllerSinRepositorio() {
        for (Class<?> c : componentesDe("controller")) {
            List<Class<?>> tipos = new ArrayList<>();
            for (Field f : c.getDeclaredFields()) {
                tipos.add(f.getType());
            }
            for (Constructor<?> k : c.getDeclaredConstructors()) {
                tipos.addAll(List.of(k.getParameterTypes()));
            }
            assertThat(tipos)
                    .as("dependencias de %s", c.getSimpleName())
                    .doesNotContain(ProductRepository.class, java.nio.file.Path.class, java.io.File.class);
        }
    }

    @Test
    @DisplayName("Los services no conocen HTTP (ni ResponseEntity ni HttpServletRequest)")
    void serviceSinHttp() {
        List<Class<?>> services = componentesDe("service");
        assertThat(services).isNotEmpty();
        for (Class<?> c : services) {
            for (Method m : c.getDeclaredMethods()) {
                List<Class<?>> tipos = new ArrayList<>(List.of(m.getParameterTypes()));
                tipos.add(m.getReturnType());
                assertThat(tipos)
                        .as("firma de %s.%s", c.getSimpleName(), m.getName())
                        .doesNotContain(org.springframework.http.ResponseEntity.class,
                                jakarta.servlet.http.HttpServletRequest.class);
            }
        }
    }

    @Test
    @DisplayName("Las entidades siguen en domain.entity y el repositorio en repository")
    void entidadesYRepositorio() {
        clase(BASE + ".domain.entity.Product");
        clase(BASE + ".domain.entity.Supplier");
        clase(BASE + ".domain.entity.Category");
        clase(BASE + ".repository.ProductRepository");
    }
}
