package kz.iitu.springlab.author;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lab 13, task 1, variant 4: AuthorService.byId is the cached read, the store is Redis (key authors::{id}).
 */
@Service
@CacheConfig(cacheNames = AuthorService.CACHE)
@Transactional(readOnly = true)
public class AuthorService {

    public static final String CACHE = "authors";

    private final AuthorRepository authors;

    public AuthorService(AuthorRepository authors) {
        this.authors = authors;
    }

    public List<AuthorDto> all() {
        return authors.findAll().stream().map(AuthorDto::of).toList();
    }

    /** A miss runs one SELECT on author; a hit runs none. A missing author is not cached (the exception escapes). */
    @Cacheable(key = "#id")
    public AuthorDto byId(long id) {
        return authors.findById(id).map(AuthorDto::of).orElseThrow(() -> new AuthorNotFoundException(id));
    }

    /** The only write path of an author: it evicts that author's entry (after the commit, see CacheConfiguration). */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(key = "#id")
    public AuthorDto update(long id, String name, String country) {
        Author a = authors.findById(id).orElseThrow(() -> new AuthorNotFoundException(id));
        a.rename(name, country);
        return AuthorDto.of(a);
    }
}
