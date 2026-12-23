package me.dio.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Connection;
import java.sql.DriverManager;

import static org.assertj.core.api.Assertions.assertThat;

// Simula o banco da Railway, que já tinha tabelas e dados antes do Flyway
@ActiveProfiles("prd")
@SpringBootTest(properties = {
        "spring.datasource.url=" + ExistingDatabaseTests.URL,
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "API_USER=tester",
        "API_PASSWORD=senha-de-teste-123"
})
class ExistingDatabaseTests {

    static final String URL = "jdbc:h2:mem:existing;MODE=PostgreSQL;DB_CLOSE_DELAY=-1";

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeAll
    static void createDatabaseWithoutFlyway() throws Exception {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "")) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/migration/V1__cria_tabelas.sql"));
            connection.createStatement().execute("insert into tb_user (name) values ('Maria')");
        }
    }

    @Test
    void keepsExistingData() {
        assertThat(jdbc.queryForList("select name from tb_user", String.class)).containsExactly("Maria");
    }

    @Test
    void marksFirstVersionAsDoneWithoutRunningIt() {
        assertThat(flyway.info().applied()).singleElement()
                .satisfies(migration -> {
                    assertThat(migration.getVersion().getVersion()).isEqualTo("1");
                    assertThat(migration.getType().isBaseline()).isTrue();
                });
        assertThat(flyway.info().pending()).isEmpty();
    }
}
