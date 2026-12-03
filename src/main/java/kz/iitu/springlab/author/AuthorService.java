package kz.iitu.springlab.author;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authors;

    public AuthorService(AuthorRepository authors) {
        this.authors = authors;
    }

    public List<AuthorDto> all() {
        return authors.findAll().stream().map(AuthorDto::of).toList();
    }

    public AuthorDto byId(long id) {
        return authors.findById(id).map(AuthorDto::of).orElseThrow(() -> new AuthorNotFoundException(id));
    }

    @Transactional
    public AuthorDto update(long id, String name, String country) {
        Author a = authors.findById(id).orElseThrow(() -> new AuthorNotFoundException(id));
        a.rename(name, country);
        return AuthorDto.of(a);
    }
}
