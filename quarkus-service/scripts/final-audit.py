"""Final V4.0 acceptance gate; verify current-run evidence, never copy credentials."""
import hashlib
import json
import math
import os
from pathlib import Path
import re
import statistics
import subprocess
import xml.etree.ElementTree as ET

ROOT=Path(__file__).resolve().parents[2]
TARGET=ROOT/"quarkus-service/target"
OUT=TARGET/"final-audit"
OUT.mkdir(parents=True,exist_ok=True)
BASE="c68d04dfea482918d89fd0ce9f647d3271c211c9"
checks={}
def require(condition,message):
    if not condition: raise ValueError(message)
def git(*args):
    return subprocess.check_output(["git","-C",str(ROOT),*args],text=True).strip()
def read(path):
    return json.loads(path.read_text())
def gate(*names):
    require(all(os.getenv("AUDIT_"+n.upper())=="success" for n in names),"Required CI gate not successful")
def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()
def manifest(path,base,expected):
    seen=set()
    for line in path.read_text().splitlines():
        h,name=line.split("  ",1)
        p=(base/name).resolve()
        require(p.is_relative_to(base.resolve()) and p.is_file(),"Invalid manifest entry")
        require(p not in seen and re.fullmatch("[0-9a-f]{64}",h) and digest(p)==h,"Manifest digest mismatch")
        seen.add(p)
    require(seen=={p.resolve() for p in expected},"Manifest inventory mismatch")
    return len(seen)
def check(code,fn):
    try: checks[code]={"status":"PASS","evidence":fn()}
    except Exception as e:
        # Only fixed validation messages or exception type; never export raw runtime logs.
        checks[code]={"status":"FAIL","reason":str(e) if type(e) is ValueError and len(str(e))<150 else type(e).__name__}
def scope():
    require(git("rev-parse","HEAD")==os.environ["GITHUB_SHA"],"Commit mismatch")
    files=git("diff","--no-renames","--name-only",BASE,"HEAD").splitlines()
    require(bool(files) and all(p.startswith(("quarkus-service/","docs/v40/")) or p in (".github/workflows/v40-quarkus-bootstrap.yml","README.md") for p in files),"Out-of-scope change")
    return {"changed_files":len(files),"commit":git("rev-parse","HEAD")}
def baseline():
    gate("baseline")
    subprocess.run(["git","-C",str(ROOT),"merge-base","--is-ancestor",BASE,"HEAD"],check=True)
    require(git("rev-parse","v3.2.0^{commit}")==BASE,"V3.2 tag moved")
    return {"baseline":BASE,"tag":"v3.2.0"}
def architecture():
    q=ROOT/"quarkus-service"
    files=["pom.xml","compose.v40.yml","frontend/package-lock.json","src/main/resources/application.properties","src/main/resources/db/migration/V1__catalogo.sql","postman/LiterAlura-V4.0.postman_collection.json"]
    require(all((q/p).is_file() for p in files),"Required module file missing")
    pom=ET.parse(q/"pom.xml").getroot()
    ns={"m":"http://maven.apache.org/POM/4.0.0"}
    deps={d.findtext("m:artifactId",namespaces=ns) for d in pom.findall(".//m:dependencies/m:dependency",ns)}
    require({"quarkus-rest-jackson","quarkus-hibernate-orm-panache","quarkus-jdbc-postgresql","quarkus-flyway","quarkus-smallrye-jwt","quarkus-messaging-kafka"}<=deps,"Required architecture dependency missing")
    gate("frontend")
    return {"module":"quarkus-service","files":files}
def acceptance():
    a=read(TARGET/"acceptance-evidence/acceptance.json")
    require(a["status"]=="PASS" and a["commit"]==os.environ["GITHUB_SHA"] and str(a["run_id"])==os.environ["GITHUB_RUN_ID"] and str(a["run_attempt"])==os.environ["GITHUB_RUN_ATTEMPT"],"Acceptance provenance mismatch")
    return a
def security():
    gate("runtime","browser")
    a=acceptance()
    require(a["suites"]["SecurityContractTest"]==dict(tests=13,failures=0,errors=0,skipped=0) and a["suites"]["OpenApiAccessTest"]==dict(tests=7,failures=0,errors=0,skipped=0),"Security suite mismatch")
    require(a["browser"]=="PASS" and a["postman"]==dict(requests=15,assertions=15,failures=0),"HTTP acceptance mismatch")
    return {"security_tests":13,"openapi_tests":7,"postman":a["postman"],"browser":a["browser"]}
def persistence():
    gate("postgres","database","runtime")
    a=acceptance()
    require(a["suites"]["PersistenceTest"]==dict(tests=6,failures=0,errors=0,skipped=0),"Persistence suite mismatch")
    return {"tests":6,"migration_and_cleanup_gate":"success"}
def kafka():
    gate("kafka","java","runtime","browser")
    require(acceptance()["suites"]["KafkaIntegrationTest"]==dict(tests=3,failures=0,errors=0,skipped=0),"Kafka suite mismatch")
    return {"tests":3,"packaged_real_delivery_gate":"success"}
def quality():
    gate("java","consolidated","acceptance_artifact")
    a=acceptance()
    require(a["junit"]==dict(tests=46,failures=0,errors=0,skipped=0),"JUnit totals mismatch")
    suites={}
    for p in (TARGET/"surefire-reports").glob("TEST-*.xml"):
        r=ET.parse(p).getroot()
        n=r.attrib["name"].split(".")[-1]
        require(n not in suites,"Duplicate suite")
        suites[n]={k:int(r.get(k,0)) for k in ("tests","failures","errors","skipped")}
    require(suites==a["suites"],"JUnit XML mismatch")
    xml=ET.parse(TARGET/"jacoco-report/jacoco.xml").getroot()
    c={}
    for kind in ("LINE","BRANCH","INSTRUCTION","METHOD","CLASS"):
        x=xml.find(f"counter[@type='{kind}']")
        covered,missed=int(x.get("covered")),int(x.get("missed"))
        require(covered>0 and missed>=0,"Invalid coverage counter")
        c[kind]=dict(covered=covered,missed=missed,percent=round(100*covered/(covered+missed),2))
    d=TARGET/"acceptance-evidence"
    require(c==a["coverage"]==read(d/"coverage.json"),"JaCoCo evidence mismatch")
    count=manifest(d/"SHA256SUMS",TARGET,list(d.glob("*.json"))+list(d.glob("*.md"))+[p for p in (TARGET/"jacoco-report").rglob("*") if p.is_file()])
    return {"junit":a["junit"],"coverage":c,"verified_hashes":count}
def docker():
    gate("docker","docker_artifact")
    d=TARGET/"docker-evidence"
    require((d/"acceptance.txt").read_text().strip()=="V40_COMPOSE_ACCEPTANCE=PASS","Compose acceptance missing")
    images={}
    for part in ("backend","frontend","postgres","kafka"):
        image=(d/f"{part}.image-id").read_text().strip()
        require(bool(re.fullmatch("sha256:[0-9a-f]{64}",image)),"Invalid image ID")
        actual=subprocess.check_output(["docker","image","inspect","--format","{{.Id}}",f"literalura-v40-{part}:ci"],text=True).strip()
        require(actual==image,"Image ID mismatch")
        report=read(d/f"{part}.trivy.json")
        require(report.get("SchemaVersion")==2 and isinstance(report.get("Results"),list) and len(report["Results"])>0,"Invalid Trivy report")
        vulns=[v for r in report["Results"] for v in (r.get("Vulnerabilities") or [])]
        require(not any(v.get("Severity") in ("HIGH","CRITICAL") for v in vulns),"High or critical finding")
        images[part]={"image_id":image,"high_critical":0,"report_sha256":digest(d/f"{part}.trivy.json")}
    return {"images":images,"compose":"PASS","hardening_ci_gate":"success"}
def benchmark():
    gate("benchmark","benchmark_artifact")
    d=TARGET/"benchmark-evidence"
    manifest(d/"SHA256SUMS",d,[d/"benchmark.json",d/"benchmark.md"])
    b=read(d/"benchmark.json")
    m=b["metadata"]
    require(b["status"]=="PASS" and m["quarkus_commit"]==os.environ["GITHUB_SHA"] and m["spring_baseline"]==BASE,"Benchmark provenance mismatch")
    require(m["trial_count"]==3 and m["requests_per_load"]==800 and m["concurrency"]==[1,4,16],"Benchmark methodology mismatch")
    trials=b["trials"]
    require(len(trials)==6 and {(r["framework"],r["trial"]) for r in trials}=={(k,i) for k in ("spring","quarkus") for i in (1,2,3)},"Invalid benchmark trials")
    for r in trials:
        require(all(math.isfinite(r[k]) and r[k]>0 for k in ("startup_ms","ready_rss_mib")),"Invalid startup metric")
        require([x["workers"] for x in r["loads"]]==[1,4,16],"Concurrency mismatch")
        for x in r["loads"]:
            require(x["requests"]==800 and x["errors"]==0,"Load acceptance failed")
            require(all(math.isfinite(x[k]) and x[k]>0 for k in ("seconds","rps","p50_ms","p95_ms","p99_ms","rss_peak_mib","cpu_seconds","cpu_core_percent")),"Invalid load metric")
            require(x["p50_ms"]<=x["p95_ms"]<=x["p99_ms"] and math.isclose(x["rps"],800/x["seconds"],rel_tol=1e-9) and math.isclose(x["cpu_core_percent"],100*x["cpu_seconds"]/x["seconds"],rel_tol=1e-9),"Inconsistent load metric")
    for kind in ("spring","quarkus"):
        rows=[r for r in trials if r["framework"]==kind]
        s=b["median"][kind]
        for k in ("startup_ms","ready_rss_mib"):
            require(s[k]==statistics.median(r[k] for r in rows),"Median mismatch")
        for i,n in enumerate((1,4,16)):
            for k in ("rps","p50_ms","p95_ms","p99_ms","cpu_core_percent","cpu_seconds","rss_peak_mib"):
                require(s["loads"][str(n)][k]==statistics.median(r["loads"][i][k] for r in rows),"Load median mismatch")
    return {"measured_requests":14400,"errors":0,"median":b["median"],"verified_hashes":2}
for code,fn in [("12A",scope),("12B",baseline),("12C",architecture),("12D",security),("12E",persistence),("12F",kafka),("12G",quality),("12H",docker),("12I",benchmark)]:
    check(code,fn)
passed=all(v["status"]=="PASS" for v in checks.values())
checks["12J"]={"status":"PASS" if passed else "FAIL","evidence":"Consolidated current-run report; publication verified separately by CI"}
report={"commit":os.getenv("GITHUB_SHA"),"run_id":os.getenv("GITHUB_RUN_ID"),"attempt":os.getenv("GITHUB_RUN_ATTEMPT"),"status":"PASS" if passed else "FAIL","checks":checks,"scope":"isolated CI acceptance, not production authorization"}
(OUT/"final-audit.json").write_text(json.dumps(report,indent=2)+"\n")
lines=["# LiterAlura V4.0 — final audit",f"Commit: {report['commit']}",f"Run: {report['run_id']}",f"Result: {report['status']}","","| Control | Result |","|---|---|"]+[f"| {k} | {v['status']} |" for k,v in checks.items()]
lines+=["","Scope: isolated CI acceptance; no production deployment authorized. Coverage is measured, not a release threshold. JWT/JDK differences limit benchmark attribution. Kafka delivery lacks durable outbox; monitor is volatile. Trivy gate covers HIGH/CRITICAL findings at scan time. No claim of complete security or production readiness."]
md="\n".join(lines)+"\n"
(OUT/"final-audit.md").write_text(md)
(OUT/"SHA256SUMS").write_text("".join(f"{digest(p)}  {p.name}\n" for p in sorted(OUT.glob("final-audit.*"))))
with open(os.environ["GITHUB_STEP_SUMMARY"],"a") as f:f.write(md)
for k,v in checks.items():print(f"V40_AUDIT_{k}={v['status']}")
print("V40_FINAL_AUDIT="+report["status"])
raise SystemExit(0 if passed else 1)
