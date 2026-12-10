# CI compatibility correction

Run 48432174835, job 148761401604: existing real integration and benchmark passed; Kafka client installation failed on CPython 3.14 because pip fell back to a source build without librdkafka headers. Full Compose and final audit were skipped. Pin setup-python to the verified v5 commit, select Python 3.12, require a binary wheel and assert the imported client version. Strict scan and acceptance gates remain unchanged. New CI approval pending.

## Runner compatibility

Run 48433002993, job 148764321826: V41_KAFKA_CLIENT_BINARY=PASS and prior real acceptance passed. Browser installation failed because ubuntu-latest resolved to Ubuntu 26.04, unsupported by Playwright 1.56.1 Chromium. Pin Ubuntu 24.04, retaining Python 3.12, the binary Kafka client, Playwright and all existing acceptance gates. Full Compose and final audit remain pending fresh CI.

## Spring image build context

Run 48434268269, job 148768732527: Python wheel and Playwright installation passed. Spring Maven build passed; Docker COPY failed because the root .dockerignore excludes target. Stage only the already-built JAR and Dockerfile in a temporary minimal context, verify the JAR SHA256 and clean the context. Root .dockerignore and all security gates remain unchanged. Fresh CI acceptance pending.

## Maven Central rate limiting

Run 48435162529, job 148771895603: foundation passed; Spring build failed resolving the unchanged Spring Boot 3.2.5 parent POM because Maven Central repeatedly returned HTTP 429. Configure Maven cache for both POMs and bounded retry only for explicit rate-limit failures (60/120/180 seconds, four total attempts), forcing Maven to retry resolution. No alternate repository, dependency changes or skipped acceptance gates. The previous Docker build-context fix has not yet been exercised by CI.

## Trivy diagnostics

Run 48435502582: Maven builds, real acceptance, Kafka binary client and Spring build context passed. All five images built. Spring image Trivy scan exited 1; exact finding IDs were not available in logs and artifact publication was skipped. Emit selected vulnerability fields from the JSON report and upload partial evidence even on failure. The original Trivy severity threshold and exit code remain mandatory. Remediation depends on the actual findings; no vulnerability exception added.
