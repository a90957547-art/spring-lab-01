package kz.iitu.springlab.review;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/books/{bookId}/reviews")
public class ReviewRestController {

    private final ReviewService service;

    public ReviewRestController(ReviewService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReviewResponse> forBook(@PathVariable long bookId) {
        return service.forBook(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse add(@PathVariable long bookId, @Valid @RequestBody ReviewRequest request,
                              @RequestParam(required = false) String reader, Principal principal) {
        // the logged-in user once security exists (lab 10); before that, ?reader=
        String who = principal != null ? principal.getName() : (reader == null ? "anonymous" : reader);
        return service.add(bookId, who, request);
    }
}
