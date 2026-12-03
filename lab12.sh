#!/usr/bin/env bash
# Lab 12 evidence. Run from the root of a lab12 checkout; needs Docker (Testcontainers)
source "$(dirname "$0")/common.sh"
L=$OUT/lab12; mkdir -p $L
docker info 2>/dev/null | head -3 > $L/00_docker.txt
# coverage BEFORE the extra test of task 5
mvn -B clean verify -Dtest='!ReviewServiceBlankCommentTest' -Dsurefire.failIfNoSpecifiedTests=false > $L/verify_before.log 2>&1
cp target/site/jacoco/jacoco.csv $L/jacoco_before.csv
cp target/site/jacoco/kz.iitu.springlab.review/ReviewService.java.html $L/ReviewService_before.html 2>/dev/null
cp -r target/site/jacoco $L/jacoco_before_site
# and AFTER, the full suite from a clean build
mvn -B clean verify > $L/verify_after.log 2>&1
cp target/site/jacoco/jacoco.csv $L/jacoco_after.csv
cp -r target/site/jacoco $L/jacoco_after_site
{
  section "./mvnw clean verify - the tests-run summary"
  grep -E "Tests run:.*-- in|^\[(INFO|ERROR|WARNING)\] Tests run:|BUILD" $L/verify_after.log
  section "Testcontainers in the log"
  grep -iE "testcontainers|postgres:17|Container .* (started|is starting)|Creating container|Ryuk" $L/verify_after.log | head -12
} > $L/01_verify.txt
python3 "$(dirname "$0")/lab12_coverage.py" $L > $L/02_coverage.txt 2>&1
