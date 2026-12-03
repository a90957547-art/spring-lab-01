package kz.iitu.springlab.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kz.iitu.springlab.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static kz.iitu.springlab.account.AccountTestSupport.ALICE;
import static kz.iitu.springlab.account.AccountTestSupport.balance;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 11, task B: does the audit record survive when the outer transaction rolls back? */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PropagationTest {

    @Autowired PropagationDemoService demo;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        AccountTestSupport.reset(jdbc);
    }

    @Test
    void requiredAuditIsRolledBackWithTheOuterTransaction() {
        assertThatThrownBy(() -> demo.withRequiredThenFail(ALICE)).isInstanceOf(IllegalStateException.class);

        assertThat(count("REQUIRED")).isZero();
        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("1000.00");
    }

    @Test
    void requiresNewAuditSurvivesTheOuterRollback() {
        assertThatThrownBy(() -> demo.withRequiresNewThenFail(ALICE)).isInstanceOf(IllegalStateException.class);

        assertThat(count("REQUIRES_NEW")).isOne();                      // committed by the inner transaction
        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("1000.00"); // the outer debit is rolled back
    }

    private int count(String action) {
        return jdbc.queryForObject("select count(*) from audit_log where action = ?", Integer.class, action);
    }
}
