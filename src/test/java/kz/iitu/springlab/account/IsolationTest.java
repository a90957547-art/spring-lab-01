package kz.iitu.springlab.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kz.iitu.springlab.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.TransactionDefinition;

import java.math.BigDecimal;

import static kz.iitu.springlab.account.AccountTestSupport.ALICE;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 11, task C, on PostgreSQL: READ_COMMITTED sees a value committed by another transaction on the second
 * read (a non-repeatable read); REPEATABLE_READ keeps the snapshot taken by its first statement.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class IsolationTest {

    @Autowired IsolationProbe probe;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        AccountTestSupport.reset(jdbc);
        System.out.println("database: " + probe.databaseProductAndVersion());
    }

    @Test
    void readCommittedSeesTheOtherTransactionsCommit() {
        var reads = probe.readTwiceWhileAnotherTransactionCommits(
                TransactionDefinition.ISOLATION_READ_COMMITTED, ALICE, new BigDecimal("777.00"));
        System.out.println("READ_COMMITTED: first read " + reads.first() + ", second read " + reads.second());

        assertThat(reads.first()).isEqualByComparingTo("1000.00");
        assertThat(reads.second()).isEqualByComparingTo("777.00");
    }

    @Test
    void repeatableReadKeepsItsSnapshot() {
        var reads = probe.readTwiceWhileAnotherTransactionCommits(
                TransactionDefinition.ISOLATION_REPEATABLE_READ, ALICE, new BigDecimal("777.00"));
        System.out.println("REPEATABLE_READ: first read " + reads.first() + ", second read " + reads.second());

        assertThat(reads.first()).isEqualByComparingTo("1000.00");
        assertThat(reads.second()).isEqualByComparingTo("1000.00");
        // the other transaction did commit - it is only invisible to the snapshot
        assertThat(AccountTestSupport.balance(jdbc, ALICE)).isEqualByComparingTo("777.00");
    }
}
