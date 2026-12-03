package kz.iitu.springlab.book;

import kz.iitu.springlab.author.Author;
import kz.iitu.springlab.author.AuthorNotFoundException;
import kz.iitu.springlab.author.AuthorRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lab 10, task 3.2: the writes are protected here as well as by the URL rules, because another
 * controller (the JSON API and the HTML form both call this class) could reach them by a different URL.
 */
@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository books;
    private final AuthorRepository authors;

    public BookService(BookRepository books, AuthorRepository authors) {
        this.books = books;
        this.authors = authors;
    }

    public List<BookResponse> all() {
        return books.findAllByOrderByIdAsc().stream().map(BookResponse::of).toList();
    }

    public BookResponse byId(long id) {
        return books.findWithAuthorById(id).map(BookResponse::of).orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponse create(BookRequest request) {
        Book saved = books.save(new Book(request.title(), request.genre(), request.year(), author(request.authorId())));
        return BookResponse.of(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponse update(long id, BookRequest request) {
        Book book = books.findWithAuthorById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.update(request.title(), request.genre(), request.year(), author(request.authorId()));
        return BookResponse.of(book);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        if (!books.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        books.deleteById(id);
    }

    private Author author(Long authorId) {
        if (authorId == null) {
            return null;
        }
        return authors.findById(authorId).orElseThrow(() -> new AuthorNotFoundException(authorId));
    }
}
