package kz.iitu.springlab.popular;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
public class PopularBookRestController {

    public record PopularBook(long bookId, String title, int reviews, BigDecimal avgRating, OffsetDateTime refreshedAt) {
    }

    private final JdbcTemplate jdbc;

    public PopularBookRestController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** What the job computed last time - read from the table, never recomputed per request. */
    @GetMapping("/api/books/popular")
    public List<PopularBook> popular() {
        return jdbc.query("select book_id, title, reviews, avg_rating, refreshed_at from popular_book "
                        + "order by reviews desc, avg_rating desc, book_id",
                (rs, i) -> new PopularBook(rs.getLong(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4),
                        rs.getObject(5, OffsetDateTime.class)));
    }
}
