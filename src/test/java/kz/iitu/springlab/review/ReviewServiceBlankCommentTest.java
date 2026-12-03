package kz.iitu.springlab.review;

import kz.iitu.springlab.book.Book;
import kz.iitu.springlab.book.BookRepository;
import kz.iitu.springlab.book.Genre;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Lab 12, task 5: the test written after reading the JaCoCo report. In ReviewService.add the line
 * "comment == null || comment.isBlank() ? null : comment.strip()" was yellow - only the non-blank way
 * through had been taken. This test takes the other two ways: no comment, and a comment of spaces.
 */
@ExtendWith(MockitoExtension.class)
class ReviewServiceBlankCommentTest {

    @Mock ReviewRepository reviews;
    @Mock BookRepository books;

    @Test
    void aMissingOrBlankCommentIsStoredAsNoComment() {
        var service = new ReviewService(reviews, books, Clock.systemUTC());
        Book dune = new Book("Dune", Genre.SCIENCE_FICTION, 1965, null);
        ReflectionTestUtils.setField(dune, "id", 1L);
        given(books.findById(1L)).willReturn(Optional.of(dune));
        given(reviews.save(any(Review.class))).willAnswer(call -> {
            Review r = call.getArgument(0);
            ReflectionTestUtils.setField(r, "id", 100L);   // what the database would assign
            return r;
        });

        service.add(1L, "user", new ReviewRequest(4, null));
        service.add(1L, "admin", new ReviewRequest(4, "   "));

        var saved = ArgumentCaptor.forClass(Review.class);
        verify(reviews, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Review::getComment).containsOnlyNulls();
    }
}
