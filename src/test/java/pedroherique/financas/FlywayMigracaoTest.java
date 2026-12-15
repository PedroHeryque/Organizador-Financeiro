package pedroherique.financas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class FlywayMigracaoTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void deveTerAplicadoAMigracaoV1() {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '1' AND success = true",
                Integer.class);

        assertEquals(1, total);
    }
}