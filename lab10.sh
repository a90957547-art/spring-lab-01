#!/usr/bin/env bash
# Lab 10 evidence. Run from the root of a lab10 checkout; lab09 checked out in ../lab09
source "$(dirname "$0")/common.sh"
L=$OUT/lab10; mkdir -p $L

# ---- task 1.2: the starter alone, on top of lab09 -------------------------------------------------
( cd ../lab09
  python3 - <<'PY'
p='pom.xml'; s=open(p).read()
s=s.replace('<dependency>\n            <groupId>org.postgresql</groupId>','<dependency>\n            <groupId>org.springframework.boot</groupId>\n            <artifactId>spring-boot-starter-security</artifactId>\n        </dependency>\n        <dependency>\n            <groupId>org.postgresql</groupId>',1)
open(p,'w').write(s)
PY
  mvn -B -q -DskipTests package
  fresh_db
  PID=$(start_app target/spring-lab-01-0.0.1-SNAPSHOT.jar $L/starter-only.log)
  wait_http http://localhost:8080/
  {
    section "Task 1.2 - spring-boot-starter-security added to lab09, no configuration"
    echo '$ curl -i -H "Accept: text/html" localhost:8080/books     (as a browser asks)'; curl -s -i -H 'Accept: text/html' localhost:8080/books | head -6
    echo; echo '$ curl -i localhost:8080/books     (curl default: Accept */*)'; curl -s -i localhost:8080/books | head -4
    echo; echo '$ curl -i localhost:8080/api/books'; curl -s -i localhost:8080/api/books | head -4
    echo; echo '$ curl -s localhost:8080/login | grep -o "<title>.*</title>"'; curl -s localhost:8080/login | grep -o "<title>.*</title>"
    echo; echo 'log:'; grep -E "Using generated security password|This generated password" $L/starter-only.log
  } > $L/01_starter_only.txt 2>&1
  kill $PID; sleep 2 )

# ---- the configured application ------------------------------------------------------------------
mvn -B -q -DskipTests package
fresh_db
PID=$(start_app target/spring-lab-01-0.0.1-SNAPSHOT.jar $L/app.log)
wait_http http://localhost:8080/
{
  section "flyway"; grep -E "Migrating schema|Successfully applied" $L/app.log | sed 's/^.*: //'
  section 'select username, password_hash from app_user;  (after the migrations, before any login)'
  psql_q "select id, username, password_hash, length(password_hash) as len, enabled from app_user order by id"
  psql_q "select u.username, r.role from user_role r join app_user u on u.id = r.user_id order by 1, 2"
} > $L/02_users_before_login.txt 2>&1

# Task 2.2: PasswordHashes twice
mvn -B -q dependency:build-classpath -Dmdep.outputFile=cp.txt >/dev/null
mvn -B -q test-compile
{ section "PasswordHashes, run 1"; java -cp "target/test-classes:target/classes:$(cat cp.txt)" kz.iitu.springlab.security.PasswordHashes
  section "PasswordHashes, run 2"; java -cp "target/test-classes:target/classes:$(cat cp.txt)" kz.iitu.springlab.security.PasswordHashes
} > $L/03_password_hashes.txt 2>&1

# Task 3.4: the access matrix with curl and real sessions (form login with the CSRF token)
login() {  # user pass jar
  rm -f $3; curl -s -c $3 -b $3 localhost:8080/login > /tmp/login.html
  tok=$(python3 -c "import re,sys;m=re.search(r'<input[^>]*name=\"_csrf\"[^>]*>',open('/tmp/login.html').read());print(re.search(r'value=\"([^\"]*)\"',m.group(0)).group(1) if m else '')")
  curl -s -o /dev/null -c $3 -b $3 -X POST localhost:8080/login --data-urlencode "username=$1" --data-urlencode "password=$2" --data-urlencode "_csrf=$tok"
}
csrf_of() { curl -s -b $1 localhost:8080/books/new > /tmp/form.html; python3 -c "import re;m=re.search(r'<input[^>]*name=\"_csrf\"[^>]*>',open('/tmp/form.html').read());print(re.search(r'value=\"([^\"]*)\"',m.group(0)).group(1) if m else '')"; }
login user user123 /tmp/u.jar; login admin admin123 /tmp/a.jar; rm -f /tmp/anon.jar; touch /tmp/anon.jar
cell() {  # jar method path
  local extra=()
  if [ "$2" = POST ]; then t=$(csrf_of $1); [ -n "$t" ] && extra=(--data-urlencode "_csrf=$t"); extra+=(--data-urlencode "title=Matrix test" --data-urlencode "genre=NOVEL" --data-urlencode "year=2020"); fi
  curl -s -o /dev/null -H 'Accept: text/html' -b $1 -X $2 "${extra[@]}" -w '%{http_code} %{redirect_url}' localhost:8080$3 | sed 's#http://localhost:8080##'
}
{
  section "Access matrix (status code and redirect target)"
  printf '%-24s | %-22s | %-22s | %-22s\n' Request Anonymous user admin
  for row in "GET /" "GET /books" "POST /books" "GET /admin" "GET /nowhere"; do
    m=${row%% *}; p=${row#* }
    printf '%-24s | %-22s | %-22s | %-22s\n' "$row" "$(cell /tmp/anon.jar $m $p)" "$(cell /tmp/u.jar $m $p)" "$(cell /tmp/a.jar $m $p)"
  done
} > $L/04_access_matrix.txt 2>&1

# Task 4.2: CSRF
{
  section "4.1 the hidden field in the source of /books/new (as admin)"
  curl -s -b /tmp/a.jar localhost:8080/books/new | grep -n '_csrf'
  section "4.2 call 1 - log in as admin WITHOUT a token, as in the listing"
  echo '$ curl -i -c cookies.txt -X POST localhost:8080/login -d "username=admin&password=admin123"'
  curl -s -i -c /tmp/c.jar -X POST localhost:8080/login -d "username=admin&password=admin123" | head -6
  echo '(the login form is CSRF-protected too, so we log in properly, with the token from the login page)'
  login admin admin123 /tmp/c.jar
  section "4.2 call 2 - POST /books with the session cookie but WITHOUT the token"
  echo '$ curl -i -b cookies.txt -X POST localhost:8080/books -d "title=Forged&genre=NOVEL&year=2020"'
  curl -s -i -b /tmp/c.jar -X POST localhost:8080/books -d "title=Forged&genre=NOVEL&year=2020" | head -6
  section "4.2 call 3 - the same request WITH the token taken from the page"
  T=$(csrf_of /tmp/c.jar); echo "token from the page: ${T:0:8}... (${#T} characters)"
  echo '$ curl -i -b cookies.txt -X POST localhost:8080/books -d "title=Genuine&genre=NOVEL&year=2020&_csrf=<token>"'
  curl -s -i -b /tmp/c.jar -X POST localhost:8080/books --data-urlencode "title=Genuine" -d "genre=NOVEL&year=2020" --data-urlencode "_csrf=$T" | head -6
  section "books table afterwards"
  psql_q "select id, title from book where title in ('Forged', 'Genuine', 'Matrix test') order by id"
} > $L/05_csrf.txt 2>&1

# Task 3.2: @PreAuthorize - the service called with no URL at all
mvn -B test -Dtest=BookServiceSecurityTest 2>&1 | grep -E "Tests run:|BUILD|FAIL" > $L/06_method_security.txt

# Variant 4 + screenshots: login as user upgrades its BCrypt hash to Argon2
python3 "$(dirname "$0")/lab10_screens.py" $L > $L/07_screens.txt 2>&1
{
  section 'select username, password_hash from app_user;  (after user and admin logged in through the browser)'
  psql_q "select id, username, password_hash, length(password_hash) as len from app_user order by id"
  section "application log: the upgrade"
  grep "re-encoded" $L/app.log | sed 's/^.*: //'
} > $L/08_users_after_login.txt 2>&1

# Task 2.4: enabled = false
psql_q "update app_user set enabled = false where username = 'user'" > /dev/null
{
  section "enabled = false for user, then a login attempt"
  login user user123 /tmp/d.jar
  echo "POST /login as user/user123 -> $(curl -s -o /dev/null -c /tmp/d2.jar -b /tmp/d.jar -H 'Accept: text/html' -X POST localhost:8080/login --data-urlencode username=user --data-urlencode password=user123 --data-urlencode _csrf=$tok -w '%{http_code} %{redirect_url}' | sed 's#http://localhost:8080##')"
  echo "then GET /books -> $(curl -s -o /dev/null -b /tmp/d2.jar -H 'Accept: text/html' -w '%{http_code} %{redirect_url}' localhost:8080/books | sed 's#http://localhost:8080##')"
  curl -s -i -u user:user123 localhost:8080/api/books | head -1
  grep -iE "disabled|DisabledException" $L/app.log | tail -2 | sed 's/^.*: //'
} > $L/09_disabled_user.txt 2>&1
psql_q "update app_user set enabled = true where username = 'user'" > /dev/null
kill $PID
mvn -B test -Dtest=PasswordEncodingTest 2>&1 | grep -E "new hash of|Tests run:|BUILD" > $L/10_variant_test.txt
