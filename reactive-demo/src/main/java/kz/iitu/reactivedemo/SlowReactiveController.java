package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

/** Lab 13, task 5: the same 300 ms wait as the catalogue's /api/slow (variant 4), three ways. */
@RestController
class SlowReactiveController {

    static final Duration DELAY = Duration.ofMillis(300);   // variant 4

    /** No thread waits: Mono.delay sets a timer; when it fires, a parallel-N thread builds the answer. */
    @GetMapping("/slow")
    Mono<Map<String, Object>> slow() {
        return Mono.delay(DELAY)
                .map(tick -> Map.of("ok", true, "thread", Thread.currentThread().getName()));
    }

    /** The mistake: Thread.sleep holds an event-loop thread for 300 ms; its other connections wait behind it. */
    @GetMapping("/blocking")
    Mono<Map<String, Object>> blocking() throws InterruptedException {
        Thread.sleep(DELAY);
        return Mono.just(Map.of("ok", true, "thread", Thread.currentThread().getName()));
    }

    /** The fix without removing the sleep: move it to boundedElastic - a pool, with a pool's limit. */
    @GetMapping("/fixed")
    Mono<Map<String, Object>> fixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(DELAY);
                    return Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
