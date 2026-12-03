package kz.iitu.springlab.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kz.iitu.springlab.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static kz.iitu.springlab.account.AccountTestSupport.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 11, task A: commit and rollback of a transfer, observed in the database with plain SQL. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TransferServiceTest {

    @Autowired TransferService service;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        AccountTestSupport.reset(jdbc);
    }

    @Test
    void transferMovesTheMoneyAndCommits() {
        service.transfer(ALICE, BOB, new BigDecimal("100.00"));

        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("900.00");
        assertThat(balance(jdbc, BOB)).isEqualByComparingTo("600.00");
    }

    @Test
    void transferOfMoreThanTheBalanceFailsAndChangesNothing() {
        assertThatThrownBy(() -> service.transfer(ALICE, BOB, new BigDecimal("1000.01")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Insufficient funds");

        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("1000.00");
        assertThat(balance(jdbc, BOB)).isEqualByComparingTo("500.00");
    }

    @Test
    void uncheckedExceptionAfterTheDebitRollsTheDebitBack() {
        assertThatThrownBy(() -> service.transferFailingAfterDebit(ALICE, BOB, new BigDecimal("100.00")))
                .isInstanceOf(IllegalStateException.class);

        // the UPDATE was flushed inside the transaction, but the transaction was rolled back
        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("1000.00");
        assertThat(balance(jdbc, BOB)).isEqualByComparingTo("500.00");
    }

    @Test
    void checkedExceptionCommitsByDefault() {
        assertThatThrownBy(() -> service.transferWithCheckedFailure(ALICE, BOB, new BigDecimal("100.00")))
                .isInstanceOf(TransferFailedException.class);

        // the method failed, yet the debit is committed: checked exceptions do not trigger a rollback
        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("900.00");
        assertThat(balance(jdbc, BOB)).isEqualByComparingTo("500.00");
    }

    @Test
    void rollbackForMakesTheCheckedExceptionRollBack() {
        assertThatThrownBy(() -> service.transferWithCheckedFailureRollbackFor(ALICE, BOB, new BigDecimal("100.00")))
                .isInstanceOf(TransferFailedException.class);

        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("1000.00");
    }
}
