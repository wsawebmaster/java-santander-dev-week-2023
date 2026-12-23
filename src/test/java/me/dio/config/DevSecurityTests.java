package me.dio.config;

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
    @CsvSource({"/v3/api-docs,200", "/users/999,404", "/h2-console/,200"})
    void allowsRequestsWithoutLogin(String path, int status) {
        assertThat(rest.getForEntity(path, String.class).getStatusCode().value()).isEqualTo(status);
    }
}
