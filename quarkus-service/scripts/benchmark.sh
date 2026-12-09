#!/usr/bin/env bash
set -euo pipefail
export BENCH_LAB
BENCH_LAB="$(mktemp -d "$RUNNER_TEMP/v40-benchmark.XXXXXX")"
cleanup() {
  docker rm -f -v literalura-v40-bench-db >/dev/null 2>&1 || true
  rm -rf "$BENCH_LAB"
}
trap cleanup EXIT
git archive c68d04dfea482918d89fd0ce9f647d3271c211c9 | tar -x -C "$BENCH_LAB" --one-top-level=spring
test -f "$BENCH_LAB/spring/pom.xml"
JAVA_HOME="$(dirname "$(dirname "$BENCH_JAVA17")")" PATH="$(dirname "$BENCH_JAVA17"):$PATH" mvn -B --no-transfer-progress -f "$BENCH_LAB/spring/pom.xml" -DskipTests package
export LITERALURA_JWT_SECRET="$(openssl rand -base64 48)"
echo "::add-mask::$LITERALURA_JWT_SECRET"
POSTGRES_PASSWORD="$V40_DB_PASSWORD" docker run -d --name literalura-v40-bench-db -p 127.0.0.1:5543:5432 -e POSTGRES_PASSWORD -e POSTGRES_USER=literalura_v40_ci -e POSTGRES_DB=literalura_v40_ci literalura-v40-postgres:ci
ready=0
for i in $(seq 1 90); do
  if docker exec literalura-v40-bench-db sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" PGCONNECT_TIMEOUT=2 psql -h 127.0.0.1 -U literalura_v40_ci -d literalura_v40_ci -At -v ON_ERROR_STOP=1 -c "SELECT 1"' 2>/dev/null | grep -qx 1; then ready=1; break; fi
  sleep 1
done
test "$ready" = 1
for topic in literalura.livros.criados literalura.v40.livros.benchmark; do
  docker exec literalura-v40-ci-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic "$topic" --partitions 1 --replication-factor 1
done
python "$GITHUB_WORKSPACE/quarkus-service/scripts/benchmark.py"
