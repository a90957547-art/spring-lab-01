# spring-lab-01 — library catalogue

RWPSF 3305 (Web Application Development with Spring Framework), IITU.
Student: Bekzhigit Asylzhan · individual variant 4.

| Branch | Laboratory work |
|---|---|
| `main` / `lab09` | catalogue on PostgreSQL, schema owned by Flyway |
| `lab10` | Spring Security, users in the database, roles, CSRF; variant 4 — Argon2 |
| `lab11` | transactions, propagation, isolation, optimistic locking, schema versioning |
| `lab12` | unit / slice / Testcontainers tests, JaCoCo; variant 4 — ReviewService |
| `lab13` | Redis cache, @Async, @Scheduled, virtual threads vs WebFlux; variant 4 |

```bash
docker compose up -d        # PostgreSQL 17 on localhost:5432, database springlab
./mvnw spring-boot:run      # http://localhost:8080
```
