package kz.iitu.springlab.book;

import kz.iitu.springlab.author.Author;
import kz.iitu.springlab.author.AuthorNotFoundException;
import kz.iitu.springlab.author.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public BookResponse create(BookRequest request) {
        Book saved = books.save(new Book(request.title(), request.genre(), request.year(), author(request.authorId())));
        return BookResponse.of(saved);
    }

    @Transactional
    public BookResponse update(long id, BookRequest request) {
        Book book = books.findWithAuthorById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.update(request.title(), request.genre(), request.year(), author(request.authorId()));
        return BookResponse.of(book);
    }

    @Transactional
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
