#!/usr/bin/env bash
set -euo pipefail
component="${1:?component required}"
case "$component" in postgres|kafka) ;; *) exit 2 ;; esac
image="literalura-${component}:hardening"
lab="$(mktemp -d "$RUNNER_TEMP/literalura-image.XXXXXX")"
trap 'rm -rf "$lab"' EXIT
docker build --pull --no-cache -f "docs/docker-hardening/Dockerfile.${component}" -t "$image" docs/docker-hardening
id="$(docker image inspect "$image" --format '{{.Id}}')"
echo "SCANNED_IMAGE_ID_${component}=$id"
docker save "$image" -o "$lab/image.tar"
sha256sum "$lab/image.tar"
docker run --rm -v "$lab:/scan:ro" aquasec/trivy:0.69.3@sha256:bcc376de8d77cfe086a917230e818dc9f8528e3c852f7b1aff648949b6258d1c image --input /scan/image.tar --scanners vuln --severity HIGH,CRITICAL --exit-code 1 --no-progress
test "$(docker image inspect "$image" --format '{{.Id}}')" = "$id"
printf '%s\n' "$id" > "$RUNNER_TEMP/literalura-${component}-scanned-id"
echo "HARDENED_IMAGE_SECURITY_${component}=PASS"
