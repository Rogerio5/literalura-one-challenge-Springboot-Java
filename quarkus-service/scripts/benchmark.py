"""Bounded, sequential benchmark against two isolated local application versions."""
import concurrent.futures
import hashlib
import http.client
import json
import math
import os
from pathlib import Path
import platform
import statistics
import subprocess
import time

ROOT = Path(os.environ["GITHUB_WORKSPACE"])
OUT = ROOT / "quarkus-service/target/benchmark-evidence"
OUT.mkdir(parents=True, exist_ok=True)
LAB = Path(os.environ["BENCH_LAB"])
BASE = "c68d04dfea482918d89fd0ce9f647d3271c211c9"
CLOCK = os.sysconf("SC_CLK_TCK")
CONFIG = {
    "spring": {"port": 8082, "health": "/actuator/health", "java": os.environ["BENCH_JAVA17"], "jar": LAB / "spring/target/literalura-0.0.1-SNAPSHOT.jar", "version": "3.2.5", "jdk": 17},
    "quarkus": {"port": 8083, "health": "/q/health/ready", "java": os.environ["BENCH_JAVA21"], "jar": ROOT / "quarkus-service/target/quarkus-app/quarkus-run.jar", "version": "3.40.2", "jdk": 21},
}
def request(port, path, token=None, method="GET", body=None, conn=None):
    own = conn is None
    c = conn or http.client.HTTPConnection("127.0.0.1", port, timeout=15)
    try:
        headers = {"Accept": "application/json"}
        if token: headers["Authorization"] = "Bearer " + token
        if body is not None: headers["Content-Type"] = "application/json"
        c.request(method, path, body=json.dumps(body) if body is not None else None, headers=headers)
        r = c.getresponse()
        raw = r.read()
        if r.status != 200 and not (method == "POST" and r.status == 201):
            raise RuntimeError(f"Unexpected HTTP {r.status} for {method} {path}")
        return json.loads(raw)
    finally:
        if own: c.close()

def sample(pid):
    fields = Path(f"/proc/{pid}/stat").read_text().rsplit(")",1)[1].split()
    cpu = (int(fields[11]) + int(fields[12])) / CLOCK
    rss = int(Path(f"/proc/{pid}/statm").read_text().split()[1]) * os.sysconf("SC_PAGE_SIZE") / 1048576
    return cpu, rss

def percentile(xs, q):
    return sorted(xs)[max(0, math.ceil(len(xs)*q)-1)]

def load(cfg, token, workers, count, pid):
    start_cpu, start_rss = sample(pid)
    start = time.perf_counter()
    def worker(n):
        lat = []
        c = http.client.HTTPConnection("127.0.0.1", cfg["port"], timeout=15)
        try:
            for i in range(n):
                t = time.perf_counter()
                rows = request(cfg["port"], "/api/v1/livros", token, conn=c)
                if not isinstance(rows,list) or len(rows)!=20:
                    raise RuntimeError("Catalog fixture mismatch")
                lat.append((time.perf_counter()-t)*1000)
            return lat
        finally: c.close()
    peaks = [start_rss]
    with concurrent.futures.ThreadPoolExecutor(max_workers=workers) as ex:
        futures = [ex.submit(worker,count//workers+(i<count%workers)) for i in range(workers)]
        while not all(f.done() for f in futures):
            peaks.append(sample(pid)[1])
            time.sleep(.02)
        lat = [x for f in futures for x in f.result()]
    elapsed = time.perf_counter()-start
    end_cpu,end_rss = sample(pid)
    peaks.append(end_rss)
    return {"workers":workers,"requests":len(lat),"errors":0,"seconds":elapsed,"rps":len(lat)/elapsed,
            "p50_ms":percentile(lat,.5),"p95_ms":percentile(lat,.95),"p99_ms":percentile(lat,.99),
            "cpu_seconds":end_cpu-start_cpu,"cpu_core_percent":100*(end_cpu-start_cpu)/elapsed,
            "rss_peak_mib":max(peaks),"rss_end_mib":end_rss}

def reset_db(name):
    subprocess.run(["docker","exec","literalura-v40-bench-db","dropdb","--if-exists","-U","literalura_v40_ci",name],check=True)
    subprocess.run(["docker","exec","literalura-v40-bench-db","createdb","-U","literalura_v40_ci",name],check=True)

def run(kind, trial):
    cfg=CONFIG[kind]
    db="bench_"+kind
    reset_db(db)
    env=os.environ.copy()
    url=f"jdbc:postgresql://127.0.0.1:5543/{db}"
    if kind=="spring":
        env.update(SPRING_PROFILES_ACTIVE="docker,security",SERVER_ADDRESS="127.0.0.1",SERVER_PORT="8082",
                   SPRING_DATASOURCE_URL=url,SPRING_DATASOURCE_USERNAME="literalura_v40_ci",
                   SPRING_DATASOURCE_PASSWORD=env["V40_DB_PASSWORD"],SPRING_SQL_INIT_MODE="never",
                   SPRING_KAFKA_BOOTSTRAP_SERVERS="127.0.0.1:9092",SPRING_KAFKA_LISTENER_AUTO_STARTUP="true",
                   LITERALURA_KAFKA_ENABLED="true",LITERALURA_ADMIN_USERNAME=env["V40_ADMIN_USERNAME"],
                   LITERALURA_USER_USERNAME=env["V40_USER_USERNAME"],
                   LITERALURA_ADMIN_PASSWORD_HASH=env["V40_ADMIN_PASSWORD_HASH"],
                   LITERALURA_USER_PASSWORD_HASH=env["V40_USER_PASSWORD_HASH"])
    else:
        env.update(V40_DB_URL=url,V40_KAFKA_TOPIC="literalura.v40.livros.benchmark")
    start=time.perf_counter()
    with (LAB/f"{kind}-{trial}.log").open("wb") as log:
        p=subprocess.Popen([cfg["java"],"-Xms128m","-Xmx512m","-XX:ActiveProcessorCount=2","-jar",str(cfg["jar"])],env=env,stdout=log,stderr=subprocess.STDOUT)
        try:
            deadline=time.monotonic()+120
            while time.monotonic()<deadline:
                if p.poll() is not None: raise RuntimeError(f"{kind} exited during startup")
                try:
                    if request(cfg["port"],cfg["health"])["status"]=="UP": break
                except (OSError,RuntimeError,ValueError): pass
                time.sleep(.2)
            else: raise RuntimeError(f"{kind} readiness timeout")
            startup=(time.perf_counter()-start)*1000
            idle_cpu,idle_rss=sample(p.pid)
            def login(role):
                return request(cfg["port"],"/api/v1/auth/login",method="POST",body={"username":env[f"V40_{role}_USERNAME"],"password":env[f"V40_{role}_PASSWORD"]})["accessToken"]
            admin=login("ADMIN")
            user=login("USER")
            author=request(cfg["port"],"/api/v1/autores",admin,"POST",{"nome":"Benchmark Author","anoNascimento":1980})
            for i in range(20):
                request(cfg["port"],"/api/v1/livros",admin,"POST",{"titulo":f"Benchmark Book {i:02}","anoPublicacao":2020,"autor":{"id":author["id"]}})
            # Equal fixtures and warmup; measurements exclude login and writes.
            load(cfg,user,4,200,p.pid)
            runs=[load(cfg,user,n,800,p.pid) for n in (1,4,16)]
            result={"framework":kind,"trial":trial,"startup_ms":startup,"ready_rss_mib":idle_rss,"loads":runs}
            print(json.dumps(result),flush=True)
            return result
        finally:
            p.terminate()
            try: p.wait(timeout=30)
            except subprocess.TimeoutExpired:
                p.kill(); p.wait()

results=[]
for trial in range(1,4):
    for kind in (("spring","quarkus") if trial%2 else ("quarkus","spring")):
        results.append(run(kind,trial))
meta={"spring_baseline":BASE,"quarkus_commit":os.environ["GITHUB_SHA"],"runner":platform.platform(),
      "logical_cpus":os.cpu_count(),"jvm_heap":"128–512 MiB","active_processor_count":2,
      "database":"PostgreSQL 16; separate fresh databases","kafka":"enabled; separate topics",
      "workload":"GET /api/v1/livros; authenticated USER; 20 synthetic books; keep-alive",
      "trial_count":3,"warmup_requests":200,"requests_per_load":800,"concurrency":[1,4,16],
      "versions":{k:{"framework":v["version"],"java":v["jdk"]} for k,v in CONFIG.items()}}
summary={}
for kind in CONFIG:
    rows=[r for r in results if r["framework"]==kind]
    summary[kind]={"startup_ms":statistics.median(r["startup_ms"] for r in rows),
                   "ready_rss_mib":statistics.median(r["ready_rss_mib"] for r in rows),
                   "loads":{str(n):{k:statistics.median(r["loads"][i][k] for r in rows) for k in ("rps","p50_ms","p95_ms","p99_ms","cpu_core_percent","cpu_seconds","rss_peak_mib")} for i,n in enumerate((1,4,16))}}
assert len(results)==6 and all(x["errors"]==0 and x["requests"]==800 for r in results for x in r["loads"])
report={"metadata":meta,"trials":results,"median":summary,"status":"PASS"}
(OUT/"benchmark.json").write_text(json.dumps(report,indent=2)+"\n")
lines=["# LiterAlura V3.2 vs V4.0 benchmark","","Three trials per framework, alternating order; median of trial metrics.","","| Metric | Spring Boot / Java 17 | Quarkus / Java 21 |","|---|---:|---:|"]
for key in ("startup_ms","ready_rss_mib"):
    lines.append(f"| {key} | {summary['spring'][key]:.2f} | {summary['quarkus'][key]:.2f} |")
for n in ("1","4","16"):
    for key in ("rps","p50_ms","p95_ms","p99_ms","cpu_core_percent","cpu_seconds","rss_peak_mib"):
        lines.append(f"| {n} workers: {key} | {summary['spring']['loads'][n][key]:.2f} | {summary['quarkus']['loads'][n][key]:.2f} |")
lines+=["","CPU percentages are process CPU seconds / wall seconds (100% = one core). RSS is sampled JVM process memory, not container memory. Startup includes fresh schema initialization and readiness. Different JDKs, JWT algorithms, migrations and framework defaults confound attribution. Shared CI runner and client overhead limit external validity. No universal performance winner or threshold asserted.","","V40_BENCHMARK_ACCEPTANCE=PASS"]
md="\n".join(lines)+"\n"
(OUT/"benchmark.md").write_text(md)
with open(os.environ["GITHUB_STEP_SUMMARY"],"a") as f: f.write(md)
(OUT/"SHA256SUMS").write_text("".join(f"{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n" for p in sorted(OUT.glob("benchmark.*"))))
print("V40_BENCHMARK_ACCEPTANCE=PASS")
