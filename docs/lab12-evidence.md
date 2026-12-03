# Lab 12 evidence — Bekzhigit Asylzhan, variant 4

Variant 4: class under unit test `ReviewService`; branch: a second review by the same reader;
extra requirement: a sorting assertion in the `@DataJpaTest`; package `kz.iitu.springlab.review`.

## ./mvnw clean verify

```
[INFO] Tests run: 33, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Docker was available; the data slice and the integration test ran on `postgres:17-alpine` (Testcontainers 2.0.5). No H2 anywhere.

## Coverage (JaCoCo 0.8.16)

```
[before] package kz.iitu.springlab.review: lines 38/41 = 92.7 %, branches 6/12 = 50.0 %
[before]   class ReviewService: lines 14/14 = 100.0 %, branches 6/8 = 75.0 %
[before] whole project: lines 254/344 = 73.8 %, branches 15/32 = 46.9 %
[after] package kz.iitu.springlab.review: lines 38/41 = 92.7 %, branches 8/12 = 66.7 %
[after]   class ReviewService: lines 14/14 = 100.0 %, branches 8/8 = 100.0 %
[after] whole project: lines 254/344 = 73.8 %, branches 17/32 = 53.1 %
[before] the comment line: pc bpc | 2 of 4 branches missed.
[after] the comment line: fc bfc | All 4 branches covered.
```

| package kz.iitu.springlab.review | lines | branches |
|---|---|---|
| before the extra test | 38/41 = 92.7 % | 6/12 = 50.0 % |
| after the extra test | 38/41 = 92.7 % | 8/12 = 66.7 % |

## The yellow line that turned green

`ReviewService.java`, line 45 — before: yellow, "2 of 4 branches missed"; after `ReviewServiceBlankCommentTest`: green, "All 4 branches covered".

```java
String comment = request.comment() == null || request.comment().isBlank() ? null : request.comment().strip();
```

## Still uncovered

`ReviewRestController.add`: `principal != null ? principal.getName() : (reader == null ? "anonymous" : reader)` — since lab 10
every POST is authenticated, so the `?reader=` / `"anonymous"` ways are dead code and should be deleted, not tested.
