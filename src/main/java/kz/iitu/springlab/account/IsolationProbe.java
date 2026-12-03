package kz.iitu.springlab.account;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

/**
 * Lab 11, task C. Transaction 1 reads a balance, transaction 2 (another thread, another connection) changes
 * it and commits, then transaction 1 reads it again. Plain JDBC is used for the reads, so that Hibernate's
 * first-level cache cannot answer the second read and hide what the database did.
 */
@Component
public class IsolationProbe {

    public record Reads(BigDecimal first, BigDecimal second) {
        public boolean changed() {
            return first.compareTo(second) != 0;
        }
    }

    private final JdbcTemplate jdbc;
    private final PlatformTransactionManager txManager;

    public IsolationProbe(JdbcTemplate jdbc, PlatformTransactionManager txManager) {
        this.jdbc = jdbc;
        this.txManager = txManager;
    }

    public Reads readTwiceWhileAnotherTransactionCommits(int isolationLevel, long accountId, BigDecimal newBalance) {
        TransactionTemplate tx1 = new TransactionTemplate(txManager);
        tx1.setIsolationLevel(isolationLevel);
        return tx1.execute(status -> {
            BigDecimal first = balance(accountId);
            Thread writer = Thread.ofPlatform().start(() -> {
                TransactionTemplate tx2 = new TransactionTemplate(txManager);
                tx2.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                tx2.executeWithoutResult(s ->
                        jdbc.update("update accounts set balance = ?, version = version + 1 where id = ?", newBalance, accountId));
            });
            try {
                writer.join();                       // transaction 2 has committed when this returns
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            BigDecimal second = balance(accountId);
            return new Reads(first, second);
        });
    }

    public String databaseProductAndVersion() {
        return jdbc.queryForObject("select version()", String.class);
    }

    private BigDecimal balance(long id) {
        return jdbc.queryForObject("select balance from accounts where id = ?", BigDecimal.class, id);
    }
}
