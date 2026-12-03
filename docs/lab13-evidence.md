# Lab 13 evidence — Bekzhigit Asylzhan, variant 4

Variant 4: `AuthorService.byId` cached in Redis; @Async: the audit-log write; @Scheduled: popular-books refresh,
`fixedRate` 10 min; load test: 300 ms delay, Tomcat pool of 10, concurrency 150.
Machine: 4 cores. Load generator: oha. Command: warm-up `oha -n 500 -c 50` (discarded), then three runs of `oha -n 2000 -c 150`.

## Ceiling computed before the run (Little's law)

- platform threads: 10 threads / 0.300 s = **33.3 req/s**
- virtual threads / Mono.delay: 150 in flight / 0.300 s = **500 req/s**
- /blocking: 4 event loops / 0.300 s = **13.3 req/s**; /fixed: 40 boundedElastic threads / 0.300 s = **133 req/s**

## Results (median of three runs)

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
|---|---|---|---|---|---|
| MVC, platform threads (pool of 10) | 150 | 33.2 | 4,817 | 5,120 | 0 |
| MVC, virtual threads | 150 | 472 | 302 | 317 | 0 |
| WebFlux, Mono.delay | 150 | 473 | 301 | 314 | 0 |
| WebFlux, Thread.sleep on the event loop | 150 | 13.3 | 4,506 | 149,016 | 0 |
| WebFlux, sleep on boundedElastic | 150 | 131 | 1,200 | 1,501 | 0 |

## Five sentences

1. With a pool of 10 platform threads each held 300 ms, Little’s law gives 10 / 0.3 = 33.3 req/s; we measured 33.2, and with 150 requests in flight the median wait is about 150 / 33 ≈ 4.5 s — the measured 4.8 s, of which only 0.3 s is the work.
2. Virtual threads remove the pool limit: every request gets its own cheap thread, so the limit becomes the 150 requests oha keeps in flight, 150 / 0.3 = 500 req/s; we measured 472 at a median of 302 ms — practically the delay itself.
3. WebFlux with Mono.delay reaches the same 473 req/s by another route: no thread waits at all, a timer fires and a parallel-N thread builds the answer.
4. Thread.sleep on the event loop collapses throughput to 13.3 req/s: Reactor Netty has only 4 event-loop threads on this 4-core machine, each blocked 300 ms, so 4 / 0.3 = 13.3 req/s, and every other connection on that loop waits behind it (p99 149 s).
5. boundedElastic recovers only part (131 req/s) because it is still a pool of blocked threads, capped at 10 × cores = 40: 40 / 0.3 = 133 req/s — the wait was moved off the event loop, not removed. What surprised us is how exactly every measurement sits just below its computed ceiling: the few per cent missing are the HTTP stack, JSON and oha sharing the same 4 cores.
