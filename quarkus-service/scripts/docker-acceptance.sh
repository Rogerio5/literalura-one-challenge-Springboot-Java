#!/usr/bin/env bash
set -euo pipefail
cd "$GITHUB_WORKSPACE/quarkus-service"
out="$PWD/target/docker-evidence"
mkdir -p "$out"
export V40_CONTAINER_KEYS
V40_CONTAINER_KEYS="$(mktemp -d "$RUNNER_TEMP/v40-container-keys.XXXXXX")"
chmod 755 "$V40_CONTAINER_KEYS"
install -m 400 "$V40_JWT_PRIVATE_KEY" "$V40_CONTAINER_KEYS/private.pem"
install -m 444 "$V40_JWT_PUBLIC_KEY" "$V40_CONTAINER_KEYS/public.pem"
sudo chown 10001:10001 "$V40_CONTAINER_KEYS/private.pem"
compose=(docker compose -f compose.v40.yml -p "literalura-v40-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}")
cleanup() { "${compose[@]}" down -v --remove-orphans; sudo rm -rf "$V40_CONTAINER_KEYS"; }
trap cleanup EXIT
for part in backend frontend postgres kafka; do
  image="literalura-v40-$part:ci"
  docker build --pull --no-cache -f "docker/Dockerfile.$part" -t "$image" .
  id="$(docker image inspect --format '{{.Id}}' "$image")"
  printf '%s\n' "$id" > "$out/$part.image-id"
  scan="$(mktemp -d "$RUNNER_TEMP/v40-scan.XXXXXX")"
  docker save "$image" -o "$scan/image.tar"
  docker run --rm -v "$scan:/scan:ro" -v "$out:/reports" aquasec/trivy:0.69.3@sha256:bcc376de8d77cfe086a917230e818dc9f8528e3c852f7b1aff648949b6258d1c image --input /scan/image.tar --scanners vuln --severity HIGH,CRITICAL --exit-code 1 --format json --output "/reports/$part.trivy.json" --no-progress
  rm -rf "$scan"
  test "$(docker image inspect --format '{{.Id}}' "$image")" = "$id"
  echo "V40_IMAGE_SCAN_$part=PASS"
done
"${compose[@]}" config --quiet
"${compose[@]}" up -d --no-build --pull never
for i in $(seq 1 90); do
  if curl -fsS http://127.0.0.1:4174/q/health/ready >/dev/null; then break; fi
  sleep 2
done
curl -fsS http://127.0.0.1:4174/q/health/ready | python -c 'import sys,json; assert json.load(sys.stdin)["status"]=="UP"'
for part in backend frontend postgres kafka; do
  cid="$("${compose[@]}" ps -q "$part")"
  test "$(docker inspect --format '{{.Image}}' "$cid")" = "$(cat "$out/$part.image-id")"
  if [[ "$part" == backend || "$part" == frontend ]]; then
    test "$(docker inspect --format '{{.Config.User}}' "$cid")" = "10001:10001"
    test "$(docker inspect --format '{{.HostConfig.ReadonlyRootfs}}' "$cid")" = true
    test "$(docker inspect --format '{{json .HostConfig.CapDrop}}' "$cid")" = '["ALL"]'
    test "$(docker exec "$cid" id -u)" = 10001
  fi
done
echo V40_COMPOSE_HARDENING=PASS
cd "$RUNNER_TEMP/v40-browser"
node browser-acceptance.mjs
cd "$GITHUB_WORKSPACE/quarkus-service"
sql() { "${compose[@]}" exec -T postgres psql -U literalura_v40_ci -d literalura_v40_ci -At -v ON_ERROR_STOP=1 -c "$1"; }
test "$(sql "SELECT count(*) FROM flyway_schema_history WHERE version='1' AND success")" = 1
test "$(sql 'SELECT count(*) FROM autor')" = 0
test "$(sql 'SELECT count(*) FROM livro')" = 0
printf 'V40_COMPOSE_ACCEPTANCE=PASS\n' | tee "$out/acceptance.txt" >> "$GITHUB_STEP_SUMMARY"
