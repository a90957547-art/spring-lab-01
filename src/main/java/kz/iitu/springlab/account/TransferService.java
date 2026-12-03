package kz.iitu.springlab.account;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Lab 11, task A: a transfer is one unit of work - both balances change, or neither does. */
@Service
public class TransferService {

    private final AccountRepository repository;

    public TransferService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();
        from.debit(amount);
        to.credit(amount);
        repository.save(from);
        repository.save(to);
    }

    /** Test case 3: an unchecked exception after the debit and before the credit -> rollback. */
    @Transactional
    public void transferFailingAfterDebit(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();
        from.debit(amount);
        repository.saveAndFlush(from);                 // the UPDATE of the debit really reaches the database
        throw new IllegalStateException("simulated failure after the debit of account " + fromId);
    }

    /**
     * Test case 4: a CHECKED exception. By default @Transactional rolls back only for RuntimeException and
     * Error, so this transaction COMMITS the debit although the method failed.
     */
    @Transactional
    public void transferWithCheckedFailure(Long fromId, Long toId, BigDecimal amount) throws TransferFailedException {
        Account from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        throw new TransferFailedException("simulated checked failure after the debit");
    }

    /** The same method with rollbackFor: now the checked exception rolls the debit back. */
    @Transactional(rollbackFor = TransferFailedException.class)
    public void transferWithCheckedFailureRollbackFor(Long fromId, Long toId, BigDecimal amount)
            throws TransferFailedException {
        Account from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        throw new TransferFailedException("simulated checked failure after the debit (rollbackFor)");
    }
}
