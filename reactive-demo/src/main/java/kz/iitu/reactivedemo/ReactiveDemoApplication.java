package kz.iitu.reactivedemo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import reactor.core.scheduler.Schedulers;

@SpringBootApplication
public class ReactiveDemoApplication {

    private static final Logger log = LoggerFactory.getLogger(ReactiveDemoApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ReactiveDemoApplication.class, args);
    }

    /**
     * The numbers that explain the measurements: Reactor Netty runs max(cores, 4) event-loop threads, and
     * boundedElastic has at most 10 x cores threads.
     */
    @Bean
    ApplicationRunner threadCounts() {
        return args -> log.info("CPU cores: {}, event-loop threads: {}, boundedElastic threads at most: {}",
                Runtime.getRuntime().availableProcessors(),
                Math.max(Runtime.getRuntime().availableProcessors(), 4),
                Schedulers.DEFAULT_BOUNDED_ELASTIC_SIZE);
    }
}
