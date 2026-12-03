#!/usr/bin/env bash
# Lab 11 evidence. Run from the root of a lab11 checkout, PostgreSQL service on localhost:5432
source "$(dirname "$0")/common.sh"
L=$OUT/lab11; mkdir -p $L
mvn -B -q -DskipTests package

# Task E: empty database -> V1..V9 (target 9), then V10 added, then a restart that applies nothing
fresh_db
{
  section "Task E.1 - empty database, start with spring.flyway.target=9 (V10 not yet written)"
  java -jar target/spring-lab-01-0.0.1-SNAPSHOT.jar --spring.flyway.target=9 \
> $L/e1.log 2>&1 &
  P=$!; for i in $(seq 60); do grep -q "Started SpringLab01Application" $L/e1.log && break; sleep 1; done; kill $P; sleep 2
  grep -E "Current version|Migrating schema|Successfully applied|up to date" $L/e1.log | sed 's/^.*: //'
  psql_q "select installed_rank, version, description, type, script, success from flyway_schema_history order by installed_rank"
  section "Task E.3 - V10__index_accounts_owner_name.sql added: start again"
  java -jar target/spring-lab-01-0.0.1-SNAPSHOT.jar > $L/e2.log 2>&1 &
  P=$!; for i in $(seq 60); do grep -q "Started SpringLab01Application" $L/e2.log && break; sleep 1; done; kill $P; sleep 2
  grep -E "Current version|Migrating schema|Successfully applied|up to date" $L/e2.log | sed 's/^.*: //'
  section "Task E.2 - restart without changes: nothing is executed again"
  java -jar target/spring-lab-01-0.0.1-SNAPSHOT.jar > $L/e3.log 2>&1 &
  P=$!; for i in $(seq 60); do grep -q "Started SpringLab01Application" $L/e3.log && break; sleep 1; done; kill $P; sleep 2
  grep -E "Current version|Migrating schema|Successfully applied|up to date" $L/e3.log | sed 's/^.*: //'
  psql_q "select installed_rank, version, description, checksum, success from flyway_schema_history where version::int >= 7 order by installed_rank"
  psql_q "\d accounts"
} > $L/01_flyway.txt 2>&1

# A successful transfer, a rejected one, over HTTP (admin, with CSRF)
fresh_db
PID=$(start_app target/spring-lab-01-0.0.1-SNAPSHOT.jar $L/app.log); wait_http http://localhost:8080/
rm -f /tmp/a.jar; curl -s -c /tmp/a.jar -u admin:admin123 localhost:8080/books/new > /tmp/p.html
T=$(grep -o 'name="_csrf" value="[^"]*"' /tmp/p.html | head -1 | sed 's/.*value="//; s/"$//')
{
  section "GET /api/accounts"; curl -s -u admin:admin123 localhost:8080/api/accounts; echo
  section "POST /api/accounts/transfers 100.00 Alice -> Bob"
  curl -s -i -b /tmp/a.jar -u admin:admin123 -H "X-CSRF-TOKEN: $T" -H 'Content-Type: application/json' \
       -d '{"fromId":1,"toId":2,"amount":100.00}' localhost:8080/api/accounts/transfers | head -1
  curl -s -u admin:admin123 localhost:8080/api/accounts; echo
  section "POST /api/accounts/transfers 5000.00 Alice -> Bob (more than the balance)"
  curl -s -b /tmp/a.jar -u admin:admin123 -H "X-CSRF-TOKEN: $T" -H 'Content-Type: application/json' \
       -d '{"fromId":1,"toId":2,"amount":5000.00}' localhost:8080/api/accounts/transfers; echo
  curl -s -u admin:admin123 localhost:8080/api/accounts; echo
} > $L/02_transfer_http.txt 2>&1
kill $PID; sleep 2

# Tasks A-D: the tests, with their own output
fresh_db
mvn -B test -Dtest='TransferServiceTest,PropagationTest,IsolationTest,OptimisticLockingTest,SchemaVersioningTest' > $L/tests_full.log 2>&1
grep -E "Tests run:|BUILD|FAIL|database: |READ_COMMITTED:|REPEATABLE_READ:|first commit:|second commit rejected:|^[0-9]+ .* (true|false)$|rolled back|Rolling back|Committing" $L/tests_full.log > $L/03_tests.txt
