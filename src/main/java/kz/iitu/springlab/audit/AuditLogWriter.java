package kz.iitu.springlab.audit;

import kz.iitu.springlab.account.AuditEntry;
import kz.iitu.springlab.account.AuditEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Lab 13, task 2, variant 4: the audit-log write runs off the request thread (async-1 ... async-8).
 * It takes plain values (the action and the book's id), not an entity: it runs after the caller's
 * transaction has ended, on another thread, and writes in a short transaction of its own (the repository's).
 */
@Service
public class AuditLogWriter {

    private static final Logger log = LoggerFactory.getLogger(AuditLogWriter.class);
    static final Duration SLOW_PART = Duration.ofSeconds(2);   // stands in for a slow, remote audit store

    private final AuditEntryRepository audit;

    public AuditLogWriter(AuditEntryRepository audit) {
        this.audit = audit;
    }

    @Async
    public CompletableFuture<Long> write(String action, long bookId, String user) {
        String thread = Thread.currentThread().getName();
        log.info("writing audit '{}' for book {} on {}", action, bookId, thread);
        try {
            Thread.sleep(SLOW_PART);
            long id = audit.save(new AuditEntry(action, "book " + bookId + " by " + user + " (written on " + thread + ")")).getId();
            log.info("audit row {} written on {}", id, thread);
            return CompletableFuture.completedFuture(id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        } catch (RuntimeException e) {
            log.error("audit '{}' for book {} failed", action, bookId, e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Task 2, broken on purpose: the same method called from inside this class. The call goes to this object,
     * not through the Spring proxy, so @Async is never applied and the caller waits the full two seconds.
     */
    public CompletableFuture<Long> writeBySelfInvocation(String action, long bookId, String user) {
        log.info("self-invocation caller on {}", Thread.currentThread().getName());
        return write(action, bookId, user);
    }
}
