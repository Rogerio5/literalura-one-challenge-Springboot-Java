# V4.1 integration core

Initial read-only integration adapter; Python standard library, no new runtime dependencies. This is a contract test harness, not an exposed HTTP gateway. Run from repository root: python -m unittest discover -s v41-integration -p "test_*.py" -v. Separate caller-supplied upstream bearer tokens; no cross-domain token forwarding. Upstream origins must be configured by trusted operator; no user-controlled routing. HTTPS required except loopback. No redirects, bounded response, timeout, fail closed. Real Spring/Quarkus runtime and Kafka acceptance are subsequent gates.
