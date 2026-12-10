#!/usr/bin/env bash
set -euo pipefail
umask 077
export LITERALURA_JWT_SECRET="$(openssl rand -base64 48)"
echo "::add-mask::$LITERALURA_JWT_SECRET"
export V41_RSA_KEYS="$(mktemp -d)" V41_GATEWAY_KEYS="$(mktemp -d)"
install -m 400 "$V40_JWT_PRIVATE_KEY" "$V41_RSA_KEYS/private.pem"
install -m 444 "$V40_JWT_PUBLIC_KEY" "$V41_RSA_KEYS/public.pem"
sudo chown -R 10001:10001 "$V41_RSA_KEYS"
compose=(docker compose -f v41-integration/compose.full-ci.yml)
cleanup() {
  "${compose[@]}" down -v --remove-orphans || true
  sudo rm -rf "$V41_RSA_KEYS" "$V41_GATEWAY_KEYS"
  if [[ -n "${spring_context:-}" ]]; then rm -rf "$spring_context"; fi
}
trap cleanup EXIT
out="$RUNNER_TEMP/v41-evidence"
mkdir -p "$out"
docker rm -f -v literalura-v40-ci-db literalura-v40-ci-kafka >/dev/null
# Use a minimal temporary build context instead of bypassing the root .dockerignore.
spring_context="$(mktemp -d "$RUNNER_TEMP/v41-spring-build.XXXXXX")"
test -s v41-integration/spring/target/literalura-0.0.1-SNAPSHOT.jar
mkdir -p "$spring_context/target"
install -m 644 v41-integration/spring/target/literalura-0.0.1-SNAPSHOT.jar "$spring_context/target/literalura-0.0.1-SNAPSHOT.jar"
install -m 644 v41-integration/Dockerfile.spring "$spring_context/Dockerfile"
test "$(sha256sum v41-integration/spring/target/literalura-0.0.1-SNAPSHOT.jar | cut -d' ' -f1)" = "$(sha256sum "$spring_context/target/literalura-0.0.1-SNAPSHOT.jar" | cut -d' ' -f1)"
docker build --pull -t literalura-v41-spring:ci "$spring_context"
rm -rf "$spring_context"
echo V41_SPRING_BUILD_CONTEXT=PASS
docker build --pull -f quarkus-service/docker/Dockerfile.backend -t literalura-v41-quarkus:ci quarkus-service
docker build --pull -t literalura-v41-gateway:ci v41-integration
for part in postgres kafka; do docker build --pull -f "quarkus-service/docker/Dockerfile.$part" -t "literalura-v41-$part:ci" quarkus-service; done
for part in spring quarkus gateway postgres kafka; do
  image="literalura-v41-$part:ci"
  docker image inspect --format '{{.Id}}' "$image" > "$out/$part.image-id"
  scan="$(mktemp -d)"
  docker save "$image" -o "$scan/image.tar"
  scan_rc=0
  docker run --rm -v "$scan:/scan:ro" -v "$out:/reports" aquasec/trivy:0.69.3@sha256:bcc376de8d77cfe086a917230e818dc9f8528e3c852f7b1aff648949b6258d1c image --input /scan/image.tar --scanners vuln --severity HIGH,CRITICAL --exit-code 1 --format json --output "/reports/$part.trivy.json" --no-progress || scan_rc=$?
  if [[ -s "$out/$part.trivy.json" ]]; then
    python3 - "$out/$part.trivy.json" <<'PY'
import json,sys
data=json.load(open(sys.argv[1]))
for result in data.get("Results") or []:
    for vuln in result.get("Vulnerabilities") or []:
        if vuln.get("Severity") in ("HIGH","CRITICAL"):
            print("V41_TRIVY_FINDING", json.dumps({k:vuln.get(k) for k in ("VulnerabilityID","PkgName","InstalledVersion","FixedVersion","Severity")},ensure_ascii=True))
PY
  fi
  if [[ "$scan_rc" != 0 ]]; then
    echo "V41_TRIVY_$part=FAIL (exit $scan_rc)"
    rm -rf "$scan"
    exit "$scan_rc"
  fi
  rm -rf "$scan"
  echo "V41_TRIVY_$part=PASS"
done
"${compose[@]}" up -d --no-build --pull never postgres kafka
ready=0
for i in $(seq 1 90); do
  if "${compose[@]}" exec -T postgres sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U literalura_v40_ci -d literalura_v40_ci -At -v ON_ERROR_STOP=1 -c "SELECT 1"' 2>/dev/null | grep -qx 1; then ready=1; break; fi
  sleep 1
done
test "$ready" = 1
"${compose[@]}" exec -T postgres psql -U literalura_v40_ci -d literalura_v40_ci -v ON_ERROR_STOP=1 -c 'CREATE DATABASE literalura_v41_spring'
ready=0
for i in $(seq 1 60); do
  if "${compose[@]}" exec -T kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list >/dev/null 2>&1; then ready=1; break; fi
  sleep 1
done
test "$ready" = 1
for topic in literalura.livros.criados literalura.v40.livros.runtime literalura.v41.continuous; do
  "${compose[@]}" exec -T kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic "$topic" --partitions 1 --replication-factor 1
done
"${compose[@]}" up -d --no-build --pull never spring quarkus
for url in http://127.0.0.1:8082/actuator/health http://127.0.0.1:8083/q/health/ready; do
  ready=0
  for i in $(seq 1 90); do
    if curl -fsS --max-time 2 "$url" | python3 -c 'import json,sys; assert json.load(sys.stdin)["status"]=="UP"' 2>/dev/null; then ready=1; break; fi
    sleep 1
  done
  test "$ready" = 1
done
"$V41_PYTHON" v41-integration/full_acceptance.py
for part in spring quarkus gateway postgres kafka; do
  cid="$("${compose[@]}" ps -q "$part")"
  test "$(docker inspect --format '{{.Image}}' "$cid")" = "$(cat "$out/$part.image-id")"
  if [[ "$part" == spring || "$part" == quarkus || "$part" == gateway ]]; then
    test "$(docker inspect --format '{{.Config.User}}' "$cid")" = 10001:10001
    test "$(docker inspect --format '{{.HostConfig.ReadonlyRootfs}}' "$cid")" = true
    test "$(docker inspect --format '{{json .HostConfig.CapDrop}}' "$cid")" = '["ALL"]'
  fi
done
echo V41_FULL_COMPOSE_HARDENING=PASS
