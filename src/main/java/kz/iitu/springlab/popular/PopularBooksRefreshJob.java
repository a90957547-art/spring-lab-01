package kz.iitu.springlab.popular;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * Lab 13, task 3, variant 4: the popular-books list is rebuilt every 10 minutes (fixedRate).
 * fixedRate is acceptable here, unlike for most jobs that touch the database: the refresh is one short
 * DELETE + INSERT ... SELECT in a single transaction (milliseconds against a 10-minute period), it is
 * idempotent, and the scheduler has a single thread, so a late run is never executed in parallel with
 * the previous one - it only starts late. The first run is right after start-up.
 */
@Component
public class PopularBooksRefreshJob {

    private static final Logger log = LoggerFactory.getLogger(PopularBooksRefreshJob.class);
    static final int TOP = 5;

    private final JdbcTemplate jdbc;

    public PopularBooksRefreshJob(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    @Transactional
    public void refresh() {
        long started = System.nanoTime();
        jdbc.update("delete from popular_book");
        int rows = jdbc.update("""
                insert into popular_book (book_id, title, reviews, avg_rating, refreshed_at)
                select b.id, b.title, count(r.id), round(avg(r.rating), 2), now()
                from book b join review r on r.book_id = b.id
                group by b.id, b.title
                order by count(r.id) desc, avg(r.rating) desc, b.id
                limit ?""", TOP);
        log.info("popular books refreshed: {} rows in {} ms (thread {})",
                rows, (System.nanoTime() - started) / 1_000_000, Thread.currentThread().getName());
    }
}
