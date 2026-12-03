package kz.iitu.springlab.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    /** The reviews of one book, newest first. */
    List<Review> findByBookIdOrderByCreatedAtDesc(Long bookId);

    boolean existsByBookIdAndReader(Long bookId, String reader);
}
