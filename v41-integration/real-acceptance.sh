#!/usr/bin/env bash
set -euo pipefail
umask 077
export LITERALURA_JWT_SECRET="$(openssl rand -base64 48)"
echo "::add-mask::$LITERALURA_JWT_SECRET"
# Resolve the Java 17 installation independently of the updated PATH.
test -x "$V41_JAVA17"
"$V41_JAVA17" -version
docker exec literalura-v40-ci-db psql -U literalura_v40_ci -d literalura_v40_ci -v ON_ERROR_STOP=1 -c 'CREATE DATABASE literalura_v41_spring'
docker exec literalura-v40-ci-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic literalura.livros.criados --partitions 1 --replication-factor 1
spring_pid=""
quarkus_pid=""
cleanup() {
  for pid in "$spring_pid" "$quarkus_pid"; do
    if [[ -n "$pid" ]]; then kill "$pid" 2>/dev/null || true; wait "$pid" 2>/dev/null || true; fi
  done
}
trap cleanup EXIT
SPRING_PROFILES_ACTIVE=docker,security SERVER_ADDRESS=127.0.0.1 SERVER_PORT=8082 \
SPRING_DATASOURCE_URL=jdbc:postgresql://127.0.0.1:5543/literalura_v41_spring \
SPRING_DATASOURCE_USERNAME=literalura_v40_ci SPRING_DATASOURCE_PASSWORD="$V40_DB_PASSWORD" \
SPRING_SQL_INIT_MODE=never SPRING_KAFKA_BOOTSTRAP_SERVERS=127.0.0.1:9092 \
SPRING_KAFKA_LISTENER_AUTO_STARTUP=true LITERALURA_KAFKA_ENABLED=true \
LITERALURA_ADMIN_USERNAME="$V40_ADMIN_USERNAME" LITERALURA_USER_USERNAME="$V40_USER_USERNAME" \
LITERALURA_ADMIN_PASSWORD_HASH="$V40_ADMIN_PASSWORD_HASH" LITERALURA_USER_PASSWORD_HASH="$V40_USER_PASSWORD_HASH" \
"$V41_JAVA17" -jar v41-integration/spring/target/literalura-0.0.1-SNAPSHOT.jar > "$RUNNER_TEMP/v41-spring.log" 2>&1 &
spring_pid=$!
java -jar quarkus-service/target/quarkus-app/quarkus-run.jar > "$RUNNER_TEMP/v41-quarkus.log" 2>&1 &
quarkus_pid=$!
for url in http://127.0.0.1:8082/actuator/health http://127.0.0.1:8083/q/health/ready; do
  ready=0
  for i in $(seq 1 90); do
    if curl -fsS --max-time 2 "$url" | python3 -c 'import json,sys; assert json.load(sys.stdin)["status"]=="UP"' 2>/dev/null; then ready=1; break; fi
    kill -0 "$spring_pid"; kill -0 "$quarkus_pid"
    sleep 1
  done
  test "$ready" = 1
done
python3 v41-integration/real_acceptance.py
