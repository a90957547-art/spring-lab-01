package kz.iitu.springlab.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/** Lab 11: the accounts over HTTP (ADMIN only, see SecurityConfiguration: /api/** writes). */
@RestController
@RequestMapping("/api/accounts")
public class AccountRestController {

    public record AccountView(long id, String ownerName, BigDecimal balance, String status, long version) {
        static AccountView of(Account a) {
            return new AccountView(a.getId(), a.getOwnerName(), a.getBalance(), a.getStatus(), a.getVersion());
        }
    }

    public record TransferRequest(@NotNull Long fromId, @NotNull Long toId, @NotNull @DecimalMin("0.01") BigDecimal amount) {
    }

    private final AccountRepository accounts;
    private final TransferService transfers;

    public AccountRestController(AccountRepository accounts, TransferService transfers) {
        this.accounts = accounts;
        this.transfers = transfers;
    }

    @GetMapping
    public List<AccountView> all() {
        return accounts.findAllByOrderByIdAsc().stream().map(AccountView::of).toList();
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transfer(@Valid @RequestBody TransferRequest request) {
        transfers.transfer(request.fromId(), request.toId(), request.amount());
    }

    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail rejected(IllegalStateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), e.getMessage());
    }

    /** Task D: a stale write is reported, never silently applied; the client must re-read and decide. */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail conflict(ObjectOptimisticLockingFailureException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The account was changed by someone else. Reload it and try again.");
        problem.setTitle("Concurrent update");
        return problem;
    }
}
