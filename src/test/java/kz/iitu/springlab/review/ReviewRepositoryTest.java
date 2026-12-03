package kz.iitu.springlab.review;

import kz.iitu.springlab.TestcontainersConfiguration;
import kz.iitu.springlab.book.Book;
import kz.iitu.springlab.book.Genre;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 12, task 3: the derived queries of ReviewRepository against PostgreSQL (the container, migrated by
 * Flyway - not an embedded database: AutoConfigureTestDatabase.Replace.NONE). Each test rolls back.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ReviewRepositoryTest {

    static final Instant T0 = Instant.parse("2026-11-01T12:00:00Z");

    @Autowired ReviewRepository repository;
    @Autowired TestEntityManager em;

    @Test
    void reviewsOfABookComeNewestFirst() {
        Book book = em.persist(new Book("Test book A", Genre.NOVEL, 2001, null));
        em.persist(new Review(book, "middle", 3, null, T0.plusSeconds(60)));
        em.persist(new Review(book, "oldest", 4, null, T0));
        em.persist(new Review(book, "newest", 5, null, T0.plusSeconds(120)));
        em.flush();
        em.clear();   // force the query to hit the database

        var found = repository.findByBookIdOrderByCreatedAtDesc(book.getId());

        // variant 4: the sorting assertion
        assertThat(found).extracting(Review::getReader).containsExactly("newest", "middle", "oldest");
        assertThat(found).extracting(Review::getCreatedAt).isSortedAccordingTo(java.util.Comparator.reverseOrder());
    }

    @Test
    void reviewsOfAnotherBookAreExcluded() {
        Book mine = em.persist(new Book("Test book B", Genre.NOVEL, 2002, null));
        Book other = em.persist(new Book("Test book C", Genre.NOVEL, 2003, null));
        em.persist(new Review(mine, "reader1", 5, null, T0));
        em.persist(new Review(other, "reader2", 1, null, T0.plusSeconds(10)));
        em.flush();
        em.clear();

        assertThat(repository.findByBookIdOrderByCreatedAtDesc(mine.getId()))
                .extracting(Review::getReader).containsExactly("reader1");
        assertThat(repository.existsByBookIdAndReader(mine.getId(), "reader1")).isTrue();
        assertThat(repository.existsByBookIdAndReader(mine.getId(), "reader2")).isFalse();
    }
}
