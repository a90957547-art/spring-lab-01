package kz.iitu.springlab.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lab 11, task B: the inner method. It is in a different bean from the outer method on purpose - a call
 * inside the same class would not go through the transactional proxy and the propagation would be ignored.
 */
@Service
public class AuditService {

    private final AuditEntryRepository audit;

    public AuditService(AuditEntryRepository audit) {
        this.audit = audit;
    }

    /** Joins the caller's transaction: commits or rolls back together with it. */
    @Transactional(propagation = Propagation.REQUIRED)
    public void recordRequired(String action, String details) {
        audit.save(new AuditEntry(action, details));
    }

    /** Suspends the caller's transaction and runs in a new one, committed when this method returns. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordRequiresNew(String action, String details) {
        audit.save(new AuditEntry(action, details));
    }
}
