package me.dio.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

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
}
