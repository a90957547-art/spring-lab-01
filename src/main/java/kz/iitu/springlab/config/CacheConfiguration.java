package kz.iitu.springlab.config;

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Lab 13, task 1. Caching is switched on here, in a class of its own - not on the application class.
 * Store and time-to-live: application.properties (Redis, 10 minutes).
 */
@Configuration
@EnableCaching
public class CacheConfiguration {

    /**
     * The eviction of AuthorService.update runs inside its transaction. A transaction-aware cache manager
     * postpones it until the commit, so a read between the eviction and the commit cannot put the old row back.
     */
    @Bean
    RedisCacheManagerBuilderCustomizer transactionAwareCache() {
        return builder -> builder.transactionAware();
    }
}
