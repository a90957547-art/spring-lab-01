package kz.iitu.springlab.account;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kz.iitu.springlab.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Lab 11, task E: what Flyway recorded in flyway_schema_history. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SchemaVersioningTest {

    @Autowired JdbcTemplate jdbc;

    @Test
    void everyMigrationIsAppliedOnceAndSuccessfully() {
        List<String> rows = jdbc.queryForList(
                "select version || ' ' || description || ' ' || success from flyway_schema_history order by installed_rank",
                String.class);
        rows.forEach(System.out::println);

        assertThat(rows).contains("7 create accounts true", "8 add account status true",
                "9 create audit log true", "10 index accounts owner name true");
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where not success", Integer.class))
                .isZero();
    }

    @Test
    void theV8ColumnAndTheV10IndexExist() {
        assertThat(jdbc.queryForObject(
                "select column_default from information_schema.columns where table_name = 'accounts' and column_name = 'status'",
                String.class)).contains("ACTIVE");
        assertThat(jdbc.queryForObject(
                "select count(*) from pg_indexes where tablename = 'accounts' and indexname = 'ix_accounts_owner_name'",
                Integer.class)).isOne();
    }
}
