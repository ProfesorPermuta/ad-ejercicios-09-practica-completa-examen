package com.repaso.examen;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import com.repaso.examen.config.AppProperties;

/**
 * Apartado 3.2. Estos tests arrancan un contexto mínimo con propiedades inventadas,
 * así que NO dependen de tu application.yml.
 */
@DisplayName("Apartado 3.2: validar la configuración al arrancar")
class ConfiguracionTest {

    @Configuration
    @EnableConfigurationProperties(AppProperties.class)
    static class Config {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(Config.class)
            .withPropertyValues(
                    "app.name=Demo",
                    "app.max-products=10",
                    "app.admin-email=admin@demo.com",
                    "app.files.import-file=in.csv",
                    "app.files.export-dir=out",
                    "app.files.audit-file=audit.log",
                    "app.security.token-expiration=60",
                    "app.security.secret=abc");

    /** Lee una propiedad tanto si AppProperties es un record (name()) como una clase (getName()). */
    private static Object leer(Object bean, String propiedad) throws Exception {
        String getter = "get" + Character.toUpperCase(propiedad.charAt(0)) + propiedad.substring(1);
        for (String nombre : new String[] {propiedad, getter}) {
            try {
                Method m = bean.getClass().getMethod(nombre);
                return m.invoke(bean);
            } catch (NoSuchMethodException ignorada) {
                // probamos el siguiente nombre
            }
        }
        throw new AssertionError("AppProperties no tiene la propiedad " + propiedad);
    }

    @Test
    @DisplayName("La clase principal registra las propiedades con @ConfigurationPropertiesScan")
    void escaneoAutomatico() {
        assertThat(ExamenApplication.class.isAnnotationPresent(ConfigurationPropertiesScan.class)).isTrue();
    }

    @Test
    @DisplayName("Con valores correctos la aplicación arranca y se enlazan los campos")
    void arrancaConValoresCorrectos() {
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            AppProperties props = context.getBean(AppProperties.class);
            assertThat(leer(props, "name")).isEqualTo("Demo");
            assertThat(leer(props, "maxProducts")).isEqualTo(10);
            assertThat(leer(props, "adminEmail")).isEqualTo("admin@demo.com");
        });
    }

    @Test
    @DisplayName("Si falta app.max-products vale 100 por defecto")
    void maxProductsPorDefecto() {
        new ApplicationContextRunner()
                .withUserConfiguration(Config.class)
                .withPropertyValues(
                        "app.name=Demo",
                        "app.admin-email=admin@demo.com",
                        "app.files.import-file=in.csv",
                        "app.files.export-dir=out",
                        "app.files.audit-file=audit.log",
                        "app.security.token-expiration=60",
                        "app.security.secret=abc")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(leer(context.getBean(AppProperties.class), "maxProducts")).isEqualTo(100);
                });
    }

    @Test
    @DisplayName("app.name vacío -> no arranca")
    void nombreVacio() {
        runner.withPropertyValues("app.name=").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("name"));
    }

    @Test
    @DisplayName("app.max-products = 0 -> no arranca (mínimo 1)")
    void maxProductsCero() {
        runner.withPropertyValues("app.max-products=0").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("maxProducts"));
    }

    @Test
    @DisplayName("app.admin-email con formato incorrecto -> no arranca")
    void emailIncorrecto() {
        runner.withPropertyValues("app.admin-email=esto-no-es-un-email").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("adminEmail"));
    }

    @Test
    @DisplayName("Falta el bloque app.files -> no arranca")
    void faltaFiles() {
        new ApplicationContextRunner()
                .withUserConfiguration(Config.class)
                .withPropertyValues(
                        "app.name=Demo",
                        "app.max-products=10",
                        "app.admin-email=admin@demo.com",
                        "app.security.token-expiration=60",
                        "app.security.secret=abc")
                .run(context -> assertThat(context.getStartupFailure()).hasStackTraceContaining("files"));
    }

    @Test
    @DisplayName("Un campo de app.files vacío -> no arranca")
    void ficheroVacio() {
        runner.withPropertyValues("app.files.export-dir=").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("exportDir"));
        runner.withPropertyValues("app.files.audit-file=").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("auditFile"));
        runner.withPropertyValues("app.files.import-file=").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("importFile"));
    }

    @Test
    @DisplayName("Falta el bloque app.security -> no arranca")
    void faltaSecurity() {
        new ApplicationContextRunner()
                .withUserConfiguration(Config.class)
                .withPropertyValues(
                        "app.name=Demo",
                        "app.max-products=10",
                        "app.admin-email=admin@demo.com",
                        "app.files.import-file=in.csv",
                        "app.files.export-dir=out",
                        "app.files.audit-file=audit.log")
                .run(context -> assertThat(context.getStartupFailure()).hasStackTraceContaining("security"));
    }

    @Test
    @DisplayName("token-expiration = 0 -> no arranca (debe ser positivo)")
    void tokenNoPositivo() {
        runner.withPropertyValues("app.security.token-expiration=0").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("tokenExpiration"));
    }

    @Test
    @DisplayName("secret vacío -> no arranca")
    void secretVacio() {
        runner.withPropertyValues("app.security.secret=").run(context ->
                assertThat(context.getStartupFailure()).hasStackTraceContaining("secret"));
    }
}
