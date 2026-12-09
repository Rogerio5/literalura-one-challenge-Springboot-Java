# Stage 11 — Comparative benchmark
Stage 10 accepted in run 48414890911. Spring Boot 3.2.5 baseline immutable commit c68d04dfea482918d89fd0ce9f647d3271c211c9, Java 17; Quarkus 3.40.2 Java 21.
11A–C: same runner, sequential alternating order, 3 fresh launches each, same PostgreSQL image, separate databases and Kafka topics, authenticated USER, 20 synthetic books, equal JVM heap and active processor count.
11D–F: time to UP health, /proc JVM RSS and process CPU seconds/core utilization.
11G–I: warmup 200 requests; 800 timed GET catalog requests each at concurrency 1,4,16, keep-alive, p50/p95/p99 nearest rank, throughput, fail on HTTP or fixture mismatch. 14,400 measured requests total. Median of per-trial metrics, not pooled percentiles.
11J: JSON trial data, Markdown comparative report, SHA256 manifest, workflow summary and artifact. Logs and credentials excluded. Cleanup on exit.
Limitations: JVM process metrics not Docker metrics; startup includes fresh schema initialization, distinct migration systems, distinct JWT algorithms and JDK versions. CPU active processor count is JVM hint not CPU quota. No universal framework attribution; CI runner variability and load client overhead apply. Benchmark runs only after full regression and container gate; no merge/deploy. First CI execution pending.
