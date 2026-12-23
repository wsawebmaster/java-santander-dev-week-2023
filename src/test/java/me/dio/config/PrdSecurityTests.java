package me.dio.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

// Usa o H2 no lugar do PostgreSQL, para nunca tocar no banco real
@ActiveProfiles("prd")
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:prd-security;MODE=PostgreSQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "API_USER=tester",
        "API_PASSWORD=senha-de-teste-123",
        "API_VIEWER_USER=visitante",
        "API_VIEWER_PASSWORD=senha-de-visita-123"
})
class PrdSecurityTests {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private AtomicInteger healthChecks;

    // Conta quantas vezes a saúde é realmente verificada
    @TestConfiguration
    static class HealthCounter {

        @Bean
        AtomicInteger healthChecks() {
            return new AtomicInteger();
        }

        @Bean
        HealthIndicator countingHealthIndicator(AtomicInteger healthChecks) {
            return () -> {
                healthChecks.incrementAndGet();
                return Health.up().build();
            };
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/users", "/users/1", "/me", "/swagger-ui.html", "/swagger-ui/index.html", "/v3/api-docs", "/error", "/outra-pagina",
            "/actuator", "/actuator/env", "/actuator/health/liveness"})
    void blocksRequestsWithoutLogin(String path) {
        assertThat(rest.getForEntity(path, String.class).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    // Os arquivos ficam em src/test/resources/static
    @ParameterizedTest
    @ValueSource(strings = {"/", "/index.html", "/assets/app.js"})
    void opensScreensWithoutLogin(String path) {
        var response = rest.getForEntity(path, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("teste");
    }

    @Test
    void showsOnlyHealthStatusWithoutLogin() {
        var response = rest.getForEntity("/actuator/health", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("{\"status\":\"UP\"}");
    }

    @Test
    void reusesHealthResponse() {
        rest.getForEntity("/actuator/health", String.class);
        int checks = healthChecks.get();
        for (int i = 0; i < 5; i++) {
            rest.getForEntity("/actuator/health", String.class);
        }
        assertThat(checks).isPositive();
        assertThat(healthChecks.get()).isEqualTo(checks);
    }

    @Test
    void blocksCreationWithoutLogin() throws Exception {
        // O cliente do TestRestTemplate não consegue ler um 401 em resposta a um POST
        var request = HttpRequest.newBuilder(URI.create(rest.getRootUri() + "/users"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.discarding());
        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    void blocksWrongPassword() {
        assertThat(rest.withBasicAuth("tester", "senha-errada-123").getForEntity("/users/1", String.class)
                .getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void allowsRequestsWithLogin() {
        var logged = rest.withBasicAuth("tester", "senha-de-teste-123");
        assertThat(logged.getForEntity("/v3/api-docs", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(logged.getForEntity("/swagger-ui/index.html", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(logged.getForEntity("/users/999", String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(logged.getForEntity("/outra-pagina", String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(logged.postForEntity("/users", user(), String.class).getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    // Sem o WWW-Authenticate, o navegador não abre a janela dele e a tela de login mostra o erro
    @Test
    void doesNotAskBrowserForLoginWhenFrontendCalls() {
        var headers = new HttpHeaders();
        headers.set("X-Requested-With", "XMLHttpRequest");

        var response = rest.exchange("/users", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE)).isNull();
    }

    @Test
    void requiresLoginToChangeAndDelete() {
        var logged = rest.withBasicAuth("tester", "senha-de-teste-123");
        logged.postForEntity("/users", new HttpEntity<>(Map.of("name", "Protegida",
                "account", Map.of("number", "protegida-1"), "card", Map.of("number", "protegida-1"))), String.class);
        String before = logged.getForObject("/users", String.class);

        for (var method : new HttpMethod[]{HttpMethod.PUT, HttpMethod.DELETE}) {
            var request = new HttpEntity<>(Map.of("name", "Invasor"));
            assertThat(rest.exchange("/users/1", method, request, String.class).getStatusCode())
                    .isEqualTo(HttpStatus.UNAUTHORIZED);
        }
        assertThat(before).contains("Protegida");
        assertThat(logged.getForObject("/users", String.class)).isEqualTo(before);
    }

    @Test
    void visitorReadsWithoutChangingAnything() {
        var editor = rest.withBasicAuth("tester", "senha-de-teste-123");
        var id = editor.postForObject("/users", Map.of("name", "Visitada", "account", Map.of("number", "visitada-1"),
                "card", Map.of("number", "visitada-1")), Map.class).get("id");
        var visitor = rest.withBasicAuth("visitante", "senha-de-visita-123");
        String before = visitor.getForObject("/users", String.class);
        assertThat(before).contains("Visitada");
        assertThat(visitor.getForEntity("/users/" + id, String.class).getStatusCode()).isEqualTo(HttpStatus.OK);

        for (var method : new HttpMethod[]{HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE}) {
            for (var path : new String[]{"/users", "/users/" + id, "/users/" + id + "/"}) {
                assertThat(visitor.exchange(path, method, new HttpEntity<>(user()), String.class).getStatusCode())
                        .as(method + " " + path).isEqualTo(HttpStatus.FORBIDDEN);
            }
        }
        for (var path : new String[]{"/v3/api-docs", "/swagger-ui/index.html", "/actuator", "/outra-pagina"}) {
            assertThat(visitor.getForEntity(path, String.class).getStatusCode()).as(path).isEqualTo(HttpStatus.FORBIDDEN);
        }
        assertThat(editor.getForObject("/users", String.class)).isEqualTo(before);
    }

    @Test
    void tellsScreensWhoCanEdit() {
        assertThat(rest.withBasicAuth("tester", "senha-de-teste-123").getForObject("/me", String.class))
                .isEqualTo("{\"canEdit\":true}");
        assertThat(rest.withBasicAuth("visitante", "senha-de-visita-123").getForObject("/me", String.class))
                .isEqualTo("{\"canEdit\":false}");
    }

    private static Map<String, Object> user() {
        return Map.of("name", "Teste", "account", Map.of("number", "1"), "card", Map.of("number", "1"));
    }
}
