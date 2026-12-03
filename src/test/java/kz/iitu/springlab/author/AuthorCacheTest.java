package kz.iitu.springlab.author;

import kz.iitu.springlab.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 13, task 1: the second byId is answered from the cache (proved by changing the row behind the
 * cache's back - the old name still comes back), and update evicts. Same annotations as in production;
 * the store here is Spring's in-memory cache (src/test/resources/config), in production Redis.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class AuthorCacheTest {

    @Autowired AuthorService service;
    @Autowired CacheManager caches;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void clear() {
        caches.getCache(AuthorService.CACHE).clear();
        jdbc.update("update author set name = 'Frank Herbert' where id = 1");
    }

    @Test
    void theSecondReadIsServedFromTheCache() {
        assertThat(service.byId(1L).name()).isEqualTo("Frank Herbert");
        jdbc.update("update author set name = 'Changed behind the cache' where id = 1");

        assertThat(service.byId(1L).name()).isEqualTo("Frank Herbert");          // no SELECT: the cached DTO
        assertThat(caches.getCache(AuthorService.CACHE).get(1L)).isNotNull();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void anUpdateEvictsTheEntry() {
        service.byId(1L);
        service.update(1L, "Frank Patrick Herbert", "USA");

        assertThat(caches.getCache(AuthorService.CACHE).get(1L)).isNull();
        assertThat(service.byId(1L).name()).isEqualTo("Frank Patrick Herbert");   // a fresh SELECT
    }
}
