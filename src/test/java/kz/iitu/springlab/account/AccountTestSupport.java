package kz.iitu.springlab.account;

import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

/** Puts the two accounts back to the state of V7__create_accounts.sql before every test. */
final class AccountTestSupport {

    static final long ALICE = 1L;
    static final long BOB = 2L;

    private AccountTestSupport() {
    }

    static void reset(JdbcTemplate jdbc) {
        jdbc.update("update accounts set balance = 1000.00, status = 'ACTIVE' where id = 1");
        jdbc.update("update accounts set balance = 500.00, status = 'ACTIVE' where id = 2");
        jdbc.update("delete from audit_log");
    }

    static BigDecimal balance(JdbcTemplate jdbc, long id) {
        return jdbc.queryForObject("select balance from accounts where id = ?", BigDecimal.class, id);
    }
}
