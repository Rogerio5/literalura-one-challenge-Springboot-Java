"""Run containerized gateway against the already-running real JVMs in CI."""
import json
import os
from pathlib import Path
import secrets
import statistics
import subprocess
import tempfile
import time
import urllib.request
import urllib.error
from gateway import issue_fixture

ROOT=Path(__file__).resolve().parent
BASE="http://127.0.0.1:8091"
def call(path,token=None,expected=200):
    request=urllib.request.Request(BASE+path,headers={"Authorization":"Bearer "+token} if token else {})
    start=time.perf_counter()
    try:
        with urllib.request.urlopen(request,timeout=10) as r:
            code,data,headers=r.status,r.read(),r.headers
    except urllib.error.HTTPError as r:
        code,data,headers=r.code,r.read(),r.headers
    assert code==expected,(path,code,expected)
    return (time.perf_counter()-start)*1000,data,headers

def run(tokens,created):
    key=secrets.token_bytes(32)
    with tempfile.TemporaryDirectory(prefix="v41-gateway-") as d:
        root=Path(d)
        for name,data in (("spring",tokens["spring"].encode()),("quarkus",tokens["quarkus"].encode()),("gateway",key)):
            p=root/name
            p.write_bytes(data)
            p.chmod(0o400)
        subprocess.run(["sudo","chown","-R","10001:10001",d],check=True)
        env={**os.environ,"V41_GATEWAY_KEYS":d}
        compose=["docker","compose","-f",str(ROOT/"compose.ci.yml")]
        try:
            subprocess.run(compose+["up","-d","--build","--wait","--wait-timeout","90"],env=env,check=True,timeout=240)
            cid=subprocess.check_output(compose+["ps","-q","gateway"],env=env,text=True).strip()
            config=json.loads(subprocess.check_output(["docker","inspect",cid],text=True))[0]
            assert config["Config"]["User"]=="10001:10001"
            host=config["HostConfig"]
            assert host["ReadonlyRootfs"] and "ALL" in host["CapDrop"]
            assert any(x.startswith("no-new-privileges") for x in host["SecurityOpt"])
            assert host["NetworkMode"]=="host" and host["PidsLimit"]==64 and host["Memory"]==134217728
            assert any(m["Destination"]=="/run/v41" and not m["RW"] for m in config["Mounts"])
            call("/api/v41/catalog",expected=401)
            token=issue_fixture(key,"USER",ttl=300)
            call("/api/v41/admin/status",token,403)
            call("/api/v41/admin/status",issue_fixture(key,"ADMIN"))
            _,data,headers=call("/api/v41/catalog",token)
            result=json.loads(data)
            assert headers["X-Request-ID"]==result["requestId"]
            assert all(dict(source=s,id=i,titulo=t) in result["items"] for s,i,t in created)
            print("V41_COMPOSE_GATEWAY_ACCEPTANCE=PASS",flush=True)
            for _ in range(10):
                call("/api/v41/catalog",token)
            samples=[]
            start=time.perf_counter()
            for _ in range(100):
                ms,data,_=call("/api/v41/catalog",token)
                assert len(json.loads(data)["items"])==len(result["items"])
                samples.append(ms)
            elapsed=time.perf_counter()-start
            ordered=sorted(samples)
            report={"requests":100,"errors":0,"workers":1,"warmup":10,
                    "p50_ms":statistics.median(samples),"p95_ms":ordered[94],
                    "p99_ms":ordered[98],"requests_per_second":100/elapsed,
                    "samples_ms":samples,"scope":"gateway + two real JVMs; sequential loopback CI"}
            evidence=Path(os.environ["RUNNER_TEMP"])/"v41-evidence"
            evidence.mkdir(exist_ok=True)
            (evidence/"benchmark.json").write_text(json.dumps(report,indent=2)+"\n")
            print("V41_INTEGRATED_BENCHMARK=PASS",flush=True)
            (evidence/"container.json").write_text(json.dumps({"nonroot":True,"read_only":True,"cap_drop_all":True,"no_new_privileges":True,"secret_mount_read_only":True,"network":"host-loopback-lab","catalog_rbac":True},indent=2)+"\n")
        finally:
            subprocess.run(compose+["down","--remove-orphans"],env=env,check=True,timeout=60)
            subprocess.run(["sudo","chown","-R",str(os.getuid())+":"+str(os.getgid()),d],check=True)
