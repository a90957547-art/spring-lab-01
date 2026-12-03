package kz.iitu.springlab.review;

import kz.iitu.springlab.book.Book;
import kz.iitu.springlab.book.BookNotFoundException;
import kz.iitu.springlab.book.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviews;
    private final BookRepository books;
    private final Clock clock;

    public ReviewService(ReviewRepository reviews, BookRepository books, Clock clock) {
        this.reviews = reviews;
        this.books = books;
        this.clock = clock;
    }

    /** Reviews of a book, newest first. A book that does not exist is a 404, not an empty list. */
    public List<ReviewResponse> forBook(long bookId) {
        if (!books.existsById(bookId)) {
            throw new BookNotFoundException(bookId);
        }
        return reviews.findByBookIdOrderByCreatedAtDesc(bookId).stream().map(ReviewResponse::of).toList();
    }

    /**
     * A reader may review a book once. A second review by the same reader is refused here, with a clear
     * message, before the unique constraint uq_review_book_reader would refuse it with a bare SQL error.
     */
    @Transactional
    public ReviewResponse add(long bookId, String reader, ReviewRequest request) {
        Book book = books.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        if (reviews.existsByBookIdAndReader(bookId, reader)) {
            throw new DuplicateReviewException(bookId, reader);
        }
        String comment = request.comment() == null || request.comment().isBlank() ? null : request.comment().strip();
        Review saved = reviews.save(new Review(book, reader, request.rating(), comment, Instant.now(clock)));
        return ReviewResponse.of(saved);
    }
}
