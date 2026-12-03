package kz.iitu.springlab.review;

import kz.iitu.springlab.book.Book;
import kz.iitu.springlab.book.BookNotFoundException;
import kz.iitu.springlab.book.BookRepository;
import kz.iitu.springlab.book.Genre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Lab 12, task 1, variant 4: ReviewService without a Spring context - JUnit 5, Mockito and AssertJ only.
 * The branch that must be covered: a second review of the same book by the same reader.
 */
@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock ReviewRepository reviews;
    @Mock BookRepository books;

    ReviewService service;
    Book dune;

    @BeforeEach
    void setUp() {
        service = new ReviewService(reviews, books, Clock.fixed(NOW, ZoneOffset.UTC));
        dune = new Book("Dune", Genre.SCIENCE_FICTION, 1965, null);
        ReflectionTestUtils.setField(dune, "id", 1L);
    }

    @Test
    void reviewsOfAnExistingBookAreReturnedAsTheRepositoryOrdersThem() {
        given(books.existsById(1L)).willReturn(true);
        given(reviews.findByBookIdOrderByCreatedAtDesc(1L)).willReturn(List.of(
                review(10L, "user", 5, NOW),
                review(11L, "admin", 4, NOW.minusSeconds(60))));

        List<ReviewResponse> result = service.forBook(1L);

        assertThat(result).extracting(ReviewResponse::reader).containsExactly("user", "admin");
        assertThat(result).extracting(ReviewResponse::rating).containsExactly(5, 4);
    }

    @Test
    void reviewsOfAMissingBookAreANotFoundNotAnEmptyList() {
        given(books.existsById(99L)).willReturn(false);

        assertThatThrownBy(() -> service.forBook(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book 99 does not exist");
    }

    @Test
    void aNewReviewIsSavedForTheRightBookReaderAndTime() {
        given(books.findById(1L)).willReturn(Optional.of(dune));
        given(reviews.existsByBookIdAndReader(1L, "user")).willReturn(false);
        given(reviews.save(any(Review.class))).willAnswer(call -> {
            Review r = call.getArgument(0);
            org.springframework.test.util.ReflectionTestUtils.setField(r, "id", 100L);   // what the database would assign
            return r;
        });

        service.add(1L, "user", new ReviewRequest(5, "  A classic.  "));

        var saved = ArgumentCaptor.forClass(Review.class);
        verify(reviews).save(saved.capture());
        assertThat(saved.getValue().getBook()).isSameAs(dune);
        assertThat(saved.getValue().getReader()).isEqualTo("user");
        assertThat(saved.getValue().getRating()).isEqualTo(5);
        assertThat(saved.getValue().getComment()).isEqualTo("A classic.");   // stripped
        assertThat(saved.getValue().getCreatedAt()).isEqualTo(NOW);          // from the fixed clock
    }

    @Test
    void aSecondReviewByTheSameReaderIsRefusedAndNothingIsSaved() {
        given(books.findById(1L)).willReturn(Optional.of(dune));
        given(reviews.existsByBookIdAndReader(1L, "user")).willReturn(true);

        assertThatThrownBy(() -> service.add(1L, "user", new ReviewRequest(3, "changed my mind")))
                .isInstanceOf(DuplicateReviewException.class)
                .hasMessage("Reader 'user' has already reviewed book 1");
        verify(reviews, never()).save(any());
    }

    private Review review(long id, String reader, int rating, Instant at) {
        Review r = new Review(dune, reader, rating, null, at);
        ReflectionTestUtils.setField(r, "id", id);
        return r;
    }
}
