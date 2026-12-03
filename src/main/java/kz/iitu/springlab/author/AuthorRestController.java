package kz.iitu.springlab.author;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorRestController {

    public record AuthorRequest(@NotBlank @Size(max = 120) String name, @Size(max = 60) String country) {
    }

    private final AuthorService service;

    public AuthorRestController(AuthorService service) {
        this.service = service;
    }

    @GetMapping
    public List<AuthorDto> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public AuthorDto byId(@PathVariable long id) {
        return service.byId(id);
    }

    @PutMapping("/{id}")
    public AuthorDto update(@PathVariable long id, @Valid @RequestBody AuthorRequest request) {
        return service.update(id, request.name(), request.country());
    }
}
