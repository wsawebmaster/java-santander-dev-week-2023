package me.dio.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class MissingCredentialsTests {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class,
                    ServletWebSecurityAutoConfiguration.class, WebMvcAutoConfiguration.class))
            .withUserConfiguration(SecurityConfig.class)
            .withPropertyValues("spring.profiles.active=prd");

    @Test
    void doesNotStartWithoutPassword() {
        runner.withPropertyValues("API_USER=tester").run(context ->
                assertThat(context).getFailure().rootCause().hasMessageContaining("API_PASSWORD"));
    }

    @Test
    void doesNotStartWithShortPassword() {
        runner.withPropertyValues("API_USER=tester", "API_PASSWORD=curta").run(context ->
                assertThat(context).getFailure().rootCause().hasMessageContaining("pelo menos"));
    }

    @Test
    void startsWithCredentials() {
        runner.withPropertyValues("API_USER=tester", "API_PASSWORD=senha-de-teste-123").run(context ->
                assertThat(context).hasNotFailed());
    }

    @ParameterizedTest
    @CsvSource({
            "visitante,,API_VIEWER_PASSWORD",
            ",senha-de-visita-123,API_VIEWER_USER",
            "visitante,curta,pelo menos",
            "Tester,senha-de-visita-123,diferentes",
            "visitante,senha-de-teste-123,diferentes"
    })
    void doesNotStartWithInvalidVisitor(String username, String password, String message) {
        runner.withPropertyValues("API_USER=tester", "API_PASSWORD=senha-de-teste-123",
                "API_VIEWER_USER=" + Objects.toString(username, ""),
                "API_VIEWER_PASSWORD=" + Objects.toString(password, "")).run(context ->
                assertThat(context).getFailure().rootCause().hasMessageContaining(message));
    }

    // Variáveis em branco, como no .env.example, valem como "sem visitante"
    @Test
    void startsWithBlankVisitor() {
        runner.withPropertyValues("API_USER=tester", "API_PASSWORD=senha-de-teste-123",
                "API_VIEWER_USER=", "API_VIEWER_PASSWORD=").run(context -> assertThat(context).hasNotFailed());
    }
}
