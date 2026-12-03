package kz.iitu.springlab.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Lab 11, task B: the outer method. It debits Alice, writes an audit record, then fails. */
@Service
public class PropagationDemoService {

    private final AccountRepository accounts;
    private final AuditService audit;

    public PropagationDemoService(AccountRepository accounts, AuditService audit) {
        this.accounts = accounts;
        this.audit = audit;
    }

    @Transactional
    public void withRequiredThenFail(long accountId) {
        accounts.findById(accountId).orElseThrow().debit(new BigDecimal("10.00"));
        audit.recordRequired("REQUIRED", "audit written inside the outer transaction");
        throw new IllegalStateException("outer transaction fails after the inner method returned");
    }

    @Transactional
    public void withRequiresNewThenFail(long accountId) {
        accounts.findById(accountId).orElseThrow().debit(new BigDecimal("10.00"));
        audit.recordRequiresNew("REQUIRES_NEW", "audit written in its own transaction");
        throw new IllegalStateException("outer transaction fails after the inner method returned");
    }
}
