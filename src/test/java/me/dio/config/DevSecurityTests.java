package me.dio.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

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
}
