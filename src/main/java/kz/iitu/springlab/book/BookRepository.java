package kz.iitu.springlab.book;

import kz.iitu.springlab.author.Author;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = "author")
    List<Book> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "author")
    Optional<Book> findWithAuthorById(Long id);

    List<Book> findByAuthorAndAvailableTrue(Author author);
}
