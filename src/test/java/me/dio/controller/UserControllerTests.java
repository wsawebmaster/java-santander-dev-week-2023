package me.dio.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("dev")
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerTests {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    @Autowired
    private TestRestTemplate rest;

    @Test
    void createsAndFindsUser() {
        var created = create(user("Ana", unique(), unique()), JsonNode.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(find(created.getBody().get("id").asLong()).get("name").asText()).isEqualTo("Ana");
    }

    @Test
    void returnsIdFirst() {
        assertThat(create(user("Ana", unique(), unique()), String.class).getBody()).startsWith("{\"id\":");
    }

    @Test
    void ignoresIdsSentByClient() {
        var original = create(user("Original", unique(), unique()), JsonNode.class).getBody();
        long id = original.get("id").asLong();
        var before = find(id);
        long accountId = original.get("account").get("id").asLong();
        long cardId = original.get("card").get("id").asLong();
        long featureId = original.get("features").get(0).get("id").asLong();

        var response = create("""
                {"id": %d, "name": "Invasor",
                 "account": {"id": %d, "number": "%s"},
                 "card": {"id": %d, "number": "%s"},
                 "features": [{"id": %d, "description": "Trocada"}]}
                """.formatted(id, accountId, unique(), cardId, unique(), featureId), JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().get("id").asLong()).isNotEqualTo(id);
        assertThat(find(id)).isEqualTo(before);
    }

    @Test
    void rejectsRepeatedAccountNumber() {
        String account = unique();
        create(user("Ana", account, unique()), String.class);

        var response = create(user("Bia", account, unique()), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(response.getBody()).isEqualTo("This Account number already exists.");
    }

    @Test
    void rejectsRepeatedCardNumber() {
        String card = unique();
        create(user("Ana", unique(), card), String.class);

        var response = create(user("Bia", unique(), card), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(response.getBody()).isEqualTo("This Card number already exists.");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"name\": \" \", \"account\": {\"number\": \"a1\"}, \"card\": {\"number\": \"c1\"}}",
            "{\"name\": \"Ana\", \"card\": {\"number\": \"c2\"}}",
            "{\"name\": \"Ana\", \"account\": {}, \"card\": {\"number\": \"c3\"}}",
            "{\"name\": \"Ana\", \"account\": {\"number\": \"a4\"}}",
            "{\"name\": \"Ana\", \"account\": {\"number\": \"a5\"}, \"card\": {\"number\": \"\"}}"
    })
    void rejectsMissingData(String body) {
        var response = create(body, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(response.getBody()).endsWith("is required.");
    }

    @Test
    void rejectsValueThatDoesNotFitInDatabase() {
        var response = create(user("N".repeat(300), unique(), unique()), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void rejectsInvalidJson() {
        assertThat(create("{\"name\": ", String.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsInvalidId() {
        assertThat(rest.getForEntity("/users/abc", String.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void keepsStatusOfUnknownPathAndWrongMethod() {
        assertThat(rest.getForEntity("/nao-existe", String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(rest.postForEntity("/users/1", null, String.class).getStatusCode())
                .isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    private JsonNode find(long id) {
        return rest.getForObject("/users/" + id, JsonNode.class);
    }

    private <T> ResponseEntity<T> create(String body, Class<T> type) {
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.postForEntity("/users", new HttpEntity<>(body, headers), type);
    }

    private static String unique() {
        return "teste-" + SEQUENCE.incrementAndGet();
    }

    private static String user(String name, String account, String card) {
        return """
                {"name": "%s", "account": {"number": "%s"}, "card": {"number": "%s"},
                 "features": [{"icon": "URL", "description": "Pix"}], "news": []}
                """.formatted(name, account, card);
    }
}
