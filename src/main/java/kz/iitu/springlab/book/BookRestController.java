package kz.iitu.springlab.book;

import jakarta.validation.Valid;
import kz.iitu.springlab.audit.AuditLogWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private static final Logger log = LoggerFactory.getLogger(BookRestController.class);

    private final BookService service;
    private final AuditLogWriter audit;

    public BookRestController(BookService service, AuditLogWriter audit) {
        this.service = service;
        this.audit = audit;
    }

    @GetMapping
    public List<BookResponse> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public BookResponse byId(@PathVariable long id) {
        return service.byId(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request,
                                               @RequestParam(defaultValue = "false") boolean auditBySelfInvocation,
                                               Principal principal) {
        BookResponse created = service.create(request);            // committed here
        log.info("book {} created on {}", created.id(), Thread.currentThread().getName());
        // Lab 13, task 2: the audit row is written only after the commit, and (normally) on another thread
        if (auditBySelfInvocation) {
            audit.writeBySelfInvocation("BOOK_CREATED", created.id(), principal.getName());
        } else {
            audit.write("BOOK_CREATED", created.id(), principal.getName());
        }
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable long id, @Valid @RequestBody BookRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
