# helpers shared by the lab scripts
set -u
OUT=${OUT:-$PWD/out}; mkdir -p "$OUT"
wait_http() {  # url [seconds]
  for i in $(seq ${2:-90}); do curl -s -o /dev/null "$1" && return 0; sleep 1; done; echo "timeout waiting for $1"; return 1; }
start_app() {  # jar logfile args...
  local jar=$1 log=$2; shift 2
  java -jar "$jar" "$@" > "$log" 2>&1 &
  echo $!
}
psql_q() { PGPASSWORD=springlab psql -h localhost -U springlab -d springlab -P pager=off -c "$1"; }
fresh_db() { PGPASSWORD=springlab psql -h localhost -U springlab -d postgres -q -c "drop database if exists springlab with (force)" -c "create database springlab"; }
section() { echo; echo "### $*"; }
