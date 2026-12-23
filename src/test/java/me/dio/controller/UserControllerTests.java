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
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("dev")
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerTests {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private TestRestTemplate rest;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    void login(TestRestTemplate template) {
        rest = template.withBasicAuth("dev", "dev");
    }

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

    @Test
    void listsUsersInOrderWithoutRepeatingItems() {
        create(user("Outra", unique(), unique()), String.class);
        long first = create(userWithItems("Ana", unique(), unique()), JsonNode.class).getBody().get("id").asLong();
        long second = create(user("Bia", unique(), unique()), JsonNode.class).getBody().get("id").asLong();

        var response = rest.getForEntity("/users", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        var ids = new ArrayList<Long>();
        response.getBody().forEach(user -> ids.add(user.get("id").asLong()));
        // Compara com o banco, para perceber se faltar alguém na lista
        assertThat(ids).contains(first, second)
                .isEqualTo(jdbc.queryForList("select id from tb_user order by id", Long.class));
        var listed = response.getBody().get(ids.indexOf(first));
        assertThat(listed.get("features")).hasSize(2);
        assertThat(listed.get("news")).hasSize(2);
        assertThat(find(first)).isEqualTo(listed);
    }

    @Test
    void updatesUserKeepingIds() {
        var original = create(userWithItems("Ana", unique(), unique()), JsonNode.class).getBody();
        long id = original.get("id").asLong();
        long featuresBefore = count("tb_feature");
        long newsBefore = count("tb_news");
        String account = unique();
        String card = unique();

        var response = update(id, """
                {"id": 999999, "name": "Ana Maria",
                 "account": {"id": 999999, "number": "%s", "agency": "0002", "balance": 10.50, "limit": 20},
                 "card": {"number": "%s", "limit": 30},
                 "features": [{"icon": "URL", "description": "Nova"}]}
                """.formatted(account, card), JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        var updated = find(id);
        assertThat(updated.get("name").asText()).isEqualTo("Ana Maria");
        assertThat(updated.get("account").get("id")).isEqualTo(original.get("account").get("id"));
        assertThat(updated.get("account").get("number").asText()).isEqualTo(account);
        assertThat(updated.get("account").get("agency").asText()).isEqualTo("0002");
        assertThat(updated.get("account").get("balance").asDouble()).isEqualTo(10.50);
        assertThat(updated.get("account").get("limit").asDouble()).isEqualTo(20);
        assertThat(updated.get("card").get("id")).isEqualTo(original.get("card").get("id"));
        assertThat(updated.get("card").get("number").asText()).isEqualTo(card);
        assertThat(updated.get("card").get("limit").asDouble()).isEqualTo(30);
        assertThat(updated.get("features")).hasSize(1);
        assertThat(updated.get("features").get(0).get("description").asText()).isEqualTo("Nova");
        assertThat(updated.get("news")).isEmpty();
        // Os itens antigos não podem sobrar no banco
        assertThat(count("tb_feature")).isEqualTo(featuresBefore - 1);
        assertThat(count("tb_news")).isEqualTo(newsBefore - 2);
    }

    @Test
    void updatesUserKeepingTheSameNumbers() {
        String account = unique();
        String card = unique();
        long id = create(user("Ana", account, card), JsonNode.class).getBody().get("id").asLong();

        assertThat(update(id, user("Bia", account, card), String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(find(id).get("name").asText()).isEqualTo("Bia");
    }

    @Test
    void rejectsUpdateWithNumbersOfAnotherUser() {
        String account = unique();
        String card = unique();
        create(user("Ana", account, card), String.class);
        long id = create(user("Bia", unique(), unique()), JsonNode.class).getBody().get("id").asLong();
        var before = find(id);

        var repeatedAccount = update(id, user("Bia", account, unique()), String.class);
        var repeatedCard = update(id, user("Bia", unique(), card), String.class);

        assertThat(repeatedAccount.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(repeatedAccount.getBody()).isEqualTo("This Account number already exists.");
        assertThat(repeatedCard.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(repeatedCard.getBody()).isEqualTo("This Card number already exists.");
        assertThat(find(id)).isEqualTo(before);
    }

    @Test
    void rejectsInvalidUpdateWithoutChangingUser() {
        long id = create(user("Ana", unique(), unique()), JsonNode.class).getBody().get("id").asLong();
        var before = find(id);

        assertThat(update(id, "{}", String.class).getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(update(id, user("N".repeat(300), unique(), unique()), String.class).getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(find(id)).isEqualTo(before);
    }

    @Test
    void deletesUserAndEverythingLinkedToIt() {
        var tables = List.of("tb_user", "tb_account", "tb_card", "tb_feature", "tb_news", "tb_user_features", "tb_user_news");
        var before = tables.stream().map(this::count).toList();
        long id = create(userWithItems("Ana", unique(), unique()), JsonNode.class).getBody().get("id").asLong();

        assertThat(delete(id).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(rest.getForEntity("/users/" + id, String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(tables.stream().map(this::count).toList()).isEqualTo(before);
        assertThat(delete(id).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void doesNotCreateUserWhenUpdatingUnknownId() {
        long before = count("tb_user");

        assertThat(update(999999, user("Ana", unique(), unique()), String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(count("tb_user")).isEqualTo(before);
    }

    @Test
    void rejectsNullBody() {
        long id = create(user("Ana", unique(), unique()), JsonNode.class).getBody().get("id").asLong();

        assertThat(create("null", String.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(update(id, "null", String.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void answersNotFoundWhenAnotherRequestDeletesFirst() throws Exception {
        for (int i = 0; i < 20; i++) {
            long id = create(userWithItems("Ana", unique(), unique()), JsonNode.class).getBody().get("id").asLong();

            Callable<Integer> delete = () -> delete(id).getStatusCode().value();

            assertThat(atTheSameTime(List.of(delete, delete, delete, delete)))
                    .containsExactlyInAnyOrder(204, 404, 404, 404);
        }
    }

    @Test
    void acceptsUpdatesAtTheSameTime() throws Exception {
        long id = create(userWithItems("Ana", unique(), unique()), JsonNode.class).getBody().get("id").asLong();
        long features = count("tb_feature");
        long news = count("tb_news");

        for (int i = 0; i < 20; i++) {
            var updates = Stream.of("A", "B", "C", "D").map(name -> {
                String body = userWithItems(name, unique(), unique());
                return (Callable<Integer>) () -> update(id, body, String.class).getStatusCode().value();
            }).toList();

            assertThat(atTheSameTime(updates)).containsOnly(200);
            assertThat(find(id).get("features")).hasSize(2);
            assertThat(count("tb_feature")).isEqualTo(features);
            assertThat(count("tb_news")).isEqualTo(news);
        }
    }

    // A barreira faz todas as requisições começarem juntas
    private static List<Integer> atTheSameTime(List<Callable<Integer>> requests) throws Exception {
        var barrier = new CyclicBarrier(requests.size());
        var executor = Executors.newFixedThreadPool(requests.size());
        try {
            var results = new ArrayList<Integer>();
            for (var result : executor.invokeAll(requests.stream().map(request -> (Callable<Integer>) () -> {
                barrier.await(10, TimeUnit.SECONDS);
                return request.call();
            }).toList())) {
                results.add(result.get());
            }
            return results;
        } finally {
            executor.shutdownNow();
        }
    }

    private long count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Long.class);
    }

    private ResponseEntity<String> delete(long id) {
        return rest.exchange("/users/" + id, HttpMethod.DELETE, null, String.class);
    }

    private <T> ResponseEntity<T> update(long id, String body, Class<T> type) {
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange("/users/" + id, HttpMethod.PUT, new HttpEntity<>(body, headers), type);
    }

    private static String userWithItems(String name, String account, String card) {
        return """
                {"name": "%s", "account": {"number": "%s"}, "card": {"number": "%s"},
                 "features": [{"description": "Pix"}, {"description": "Pagar"}],
                 "news": [{"description": "Um"}, {"description": "Dois"}]}
                """.formatted(name, account, card);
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
