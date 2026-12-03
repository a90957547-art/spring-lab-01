#!/usr/bin/env bash
# Lab 13 evidence (variant 4). Run from the root of a lab13 checkout; PostgreSQL and Redis services, Docker
source "$(dirname "$0")/common.sh"
L=$OUT/lab13; mkdir -p $L
nproc > $L/cores.txt; lscpu | grep 'Model name' >> $L/cores.txt
mvn -B -q -DskipTests package
mvn -B -q -DskipTests -f reactive-demo/pom.xml package
JAR=target/spring-lab-01-0.0.1-SNAPSHOT.jar
fresh_db

# Task 3 runs for the whole job: a separate instance on port 8090 with the real fixedRate of 10 minutes
SCHED=$(start_app $JAR $L/scheduled.log --server.port=8090)
date -u +"scheduled instance started at %H:%M:%S UTC" > $L/03_scheduled_start.txt
wait_http http://localhost:8090/actuator/health

# ---- Task 1: cache -------------------------------------------------------------------------------
PID=$(start_app $JAR $L/app.log); wait_http http://localhost:8080/actuator/health
sel() { grep -c "from author" $L/app.log; }
rm -f /tmp/a.jar; curl -s -c /tmp/a.jar -u admin:admin123 localhost:8080/books/new > /tmp/p.html
T=$(grep -o 'name="_csrf" value="[^"]*"' /tmp/p.html | head -1 | sed 's/.*value="//; s/"$//')
RC=$(docker ps -qf ancestor=redis:7-alpine)
{
  section "Task 1 - AuthorService.byId cached in Redis (variant 4)"
  a=$(sel); echo '$ curl -u user:user123 localhost:8080/api/authors/1'; curl -s -u user:user123 localhost:8080/api/authors/1; echo
  b=$(sel); echo "-> select ... from author logged: $((b-a))"
  echo '$ curl -u user:user123 localhost:8080/api/authors/1'; curl -s -u user:user123 localhost:8080/api/authors/1; echo
  c=$(sel); echo "-> select ... from author logged: $((c-b))"
  echo; echo '$ redis-cli KEYS "authors*"'; docker exec $RC redis-cli KEYS 'authors*'
  echo '$ redis-cli TTL authors::1'; docker exec $RC redis-cli TTL 'authors::1'
  echo; echo '$ curl -u admin:admin123 localhost:8080/actuator/caches'; curl -s -u admin:admin123 localhost:8080/actuator/caches; echo
  echo; echo '$ curl -u admin:admin123 -X PUT localhost:8080/api/authors/1 -d {"name":"Frank Patrick Herbert","country":"USA"}'
  curl -s -b /tmp/a.jar -u admin:admin123 -H "X-CSRF-TOKEN: $T" -H 'Content-Type: application/json' -X PUT \
       -d '{"name":"Frank Patrick Herbert","country":"USA"}' localhost:8080/api/authors/1; echo
  echo '$ redis-cli KEYS "authors*"'; docker exec $RC redis-cli KEYS 'authors*'; echo "(empty: evicted)"
  d=$(sel); curl -s -u user:user123 localhost:8080/api/authors/1; echo; e=$(sel)
  echo "-> select ... from author logged: $((e-d))"
  section "the SELECTs in the application log"
  grep -A1 "org.hibernate.SQL" $L/app.log | grep -i "from author" | sed 's/^.*org.hibernate.SQL *: //' | head -5
} > $L/01_cache.txt 2>&1

# ---- Task 2: @Async ------------------------------------------------------------------------------
{
  section "Task 2 - the audit-log write on @Async (variant 4)"
  for i in 1 2 3; do
    echo "POST /api/books (through the proxy): $(curl -s -o /dev/null -w '%{http_code} %{time_total} s' -b /tmp/a.jar -u admin:admin123 -H "X-CSRF-TOKEN: $T" -H 'Content-Type: application/json' -d "{\"title\":\"Async $i\",\"genre\":\"NOVEL\",\"year\":2020}" localhost:8080/api/books)"
  done
  sleep 3
  for i in 1 2 3; do
    echo "POST /api/books?auditBySelfInvocation=true: $(curl -s -o /dev/null -w '%{http_code} %{time_total} s' -b /tmp/a.jar -u admin:admin123 -H "X-CSRF-TOKEN: $T" -H 'Content-Type: application/json' -d "{\"title\":\"Self $i\",\"genre\":\"NOVEL\",\"year\":2020}" 'localhost:8080/api/books?auditBySelfInvocation=true')"
  done
  sleep 3
  section "application log"
  grep -E "book [0-9]+ created on|writing audit|audit row [0-9]+ written|self-invocation caller" $L/app.log | sed -E 's/^([0-9T:.-]+)Z? +INFO [0-9]+ --- \[spring-lab-01\] \[ *([^]]+)\] [^:]+: /\1 [\2] /'
  section "select * from audit_log"
  psql_q "select id, action, details from audit_log order by id"
} > $L/02_async.txt 2>&1
kill $PID; sleep 3

# ---- Task 4: platform vs virtual threads (300 ms, pool 10, c=150) --------------------------------
run_mvc() {  # label extra-args
  local P; P=$(start_app $JAR $L/perf.log "$@"); wait_http http://localhost:8080/api/slow
  echo "thread field: $(curl -s localhost:8080/api/slow)"
  ./oha -n 500 -c 50 --no-tui http://localhost:8080/api/slow > /dev/null
  for r in 1 2 3; do echo "--- run $r"; ./oha -n 2000 -c 150 --no-tui http://localhost:8080/api/slow; done
  kill $P; sleep 3
}
{ section "MVC, platform threads (pool of 10)"; run_mvc --spring.profiles.active=perf; } > $L/04_platform.txt 2>&1
{ section "MVC, virtual threads"; run_mvc --spring.profiles.active=perf,vt; } > $L/05_virtual.txt 2>&1

# ---- Task 5: WebFlux ----------------------------------------------------------------------------
RP=$(start_app reactive-demo/target/reactive-demo-0.0.1-SNAPSHOT.jar $L/reactive.log); wait_http http://localhost:8081/slow
{
  grep -E "Netty started|CPU cores" $L/reactive.log | sed 's/^.*: //'
  for ep in slow blocking fixed; do
    section "WebFlux /$ep"
    echo "thread field: $(curl -s localhost:8081/$ep)"
    ./oha -n 500 -c 50 --no-tui http://localhost:8081/$ep > /dev/null
    for r in 1 2 3; do echo "--- run $r"; ./oha -n 2000 -c 150 --no-tui http://localhost:8081/$ep; done
  done
} > $L/06_webflux.txt 2>&1
kill $RP

# ---- Tests ---------------------------------------------------------------------------------------
mvn -B verify > $L/verify.log 2>&1
grep -E "Tests run:.*-- in|^\[(INFO|ERROR)\] Tests run:|BUILD" $L/verify.log > $L/07_tests.txt
mvn -B -f reactive-demo/pom.xml verify 2>&1 | grep -E "Tests run:|BUILD" >> $L/07_tests.txt

# ---- Task 3: wait until the scheduled instance has run at least twice (fixedRate 10 min) -----------
for i in $(seq 900); do [ "$(grep -c 'popular books refreshed' $L/scheduled.log)" -ge 2 ] && break; sleep 1; done
{
  cat $L/03_scheduled_start.txt
  section "Task 3 - PopularBooksRefreshJob, fixedRate 10 min (variant 4)"
  grep "popular books refreshed" $L/scheduled.log | sed -E 's/^([0-9T:.-]+)Z? +INFO [0-9]+ --- \[spring-lab-01\] \[ *([^]]+)\] [^:]+: /\1 [\2] /'
  section "GET /api/books/popular"
  curl -s -u user:user123 localhost:8090/api/books/popular; echo
} > $L/03_scheduled.txt 2>&1
kill $SCHED
