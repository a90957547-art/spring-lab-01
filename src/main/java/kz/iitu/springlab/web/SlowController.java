package kz.iitu.springlab.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

/**
 * Lab 13, task 4: an endpoint that only waits, so that the load test measures the threads and nothing else.
 * It exists only with the perf profile, and only that profile lets it through without a login
 * (SecurityConfiguration) - a normal start has neither the endpoint nor the permission.
 */
@Profile("perf")
@RestController
class SlowController {

    static final Duration DELAY = Duration.ofMillis(300);   // variant 4

    @GetMapping("/api/slow")
    Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(DELAY);
        return Map.of("ok", true, "thread", Thread.currentThread().toString());
    }
}
