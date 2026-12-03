package kz.iitu.springlab.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import kz.iitu.springlab.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static kz.iitu.springlab.account.AccountTestSupport.ALICE;
import static kz.iitu.springlab.account.AccountTestSupport.balance;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Lab 11, task D: two copies of the same row; the stale one must not overwrite the fresh one. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OptimisticLockingTest {

    @Autowired AccountRepository accounts;
    @Autowired PlatformTransactionManager txManager;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        AccountTestSupport.reset(jdbc);
    }

    @Test
    void theStaleCopyIsRejected() {
        TransactionTemplate tx = new TransactionTemplate(txManager);

        // 1. two independent persistence contexts load the same account (same version)
        Account first = tx.execute(s -> accounts.findById(ALICE).orElseThrow());
        Account second = tx.execute(s -> accounts.findById(ALICE).orElseThrow());
        assertThat(first.getVersion()).isEqualTo(second.getVersion());
        long versionBefore = first.getVersion();

        // 2. the first copy is updated and committed: version + 1
        first.debit(new BigDecimal("100.00"));
        tx.executeWithoutResult(s -> accounts.save(first));
        System.out.println("first commit: balance 900.00, version " + versionBefore + " -> " + (versionBefore + 1));

        // 3. the second, stale copy still carries the old version: UPDATE ... WHERE version = old matches 0 rows
        second.credit(new BigDecimal("50.00"));
        assertThatThrownBy(() -> tx.executeWithoutResult(s -> accounts.save(second)))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class)
                .satisfies(e -> System.out.println("second commit rejected: " + e.getClass().getSimpleName()
                        + " - " + e.getMessage()));

        // 4. the first update was not silently overwritten
        assertThat(balance(jdbc, ALICE)).isEqualByComparingTo("900.00");
        assertThat(jdbc.queryForObject("select version from accounts where id = 1", Long.class))
                .isEqualTo(versionBefore + 1);
    }
}
