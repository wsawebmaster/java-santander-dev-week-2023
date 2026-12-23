package me.dio.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("dev")
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DevSecurityTests {

    @Autowired
    private TestRestTemplate rest;

    @ParameterizedTest
    @CsvSource({"/v3/api-docs,200", "/swagger-ui/index.html,200", "/h2-console/,200"})
    void allowsRequestsWithoutLogin(String path, int status) {
        assertThat(rest.getForEntity(path, String.class).getStatusCode().value()).isEqualTo(status);
    }

    @Test
    void requiresLoginForUsers() {
        assertThat(rest.getForEntity("/users", String.class).getStatusCode().value()).isEqualTo(401);
        assertThat(rest.withBasicAuth("dev", "errada").getForEntity("/users", String.class).getStatusCode().value())
                .isEqualTo(401);
        assertThat(rest.withBasicAuth("dev", "dev").getForEntity("/users", String.class).getStatusCode().value())
                .isEqualTo(200);
    }

    @Test
    void visitorOnlyReads() {
        var visitor = rest.withBasicAuth("visitante", "visitante");
        assertThat(visitor.getForEntity("/users", String.class).getStatusCode().value()).isEqualTo(200);
        assertThat(visitor.getForObject("/me", String.class)).isEqualTo("{\"canEdit\":false}");
        assertThat(visitor.postForEntity("/users", Map.of("name", "x"), String.class).getStatusCode().value())
                .isEqualTo(403);
    }
}
