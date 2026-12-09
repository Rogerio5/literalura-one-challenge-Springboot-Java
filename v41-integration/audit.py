import hashlib
import json
import os
from pathlib import Path
import subprocess

def main():
    base="4365c9be547c2925c42f76aa8ddcb6c039e9e536"
    subprocess.run(["git","merge-base","--is-ancestor",base,"HEAD"],check=True)
    assert subprocess.check_output(["git","rev-parse","v3.2.0^{commit}"],text=True).strip()=="c68d04dfea482918d89fd0ce9f647d3271c211c9"
    paths=subprocess.check_output(["git","diff","--no-renames","--name-only",base,"HEAD"],text=True).splitlines()
    assert paths and all(p.startswith(("v41-integration/","docs/v41/")) or p==".github/workflows/v41-integration.yml" for p in paths)
    root=Path(os.environ["RUNNER_TEMP"])/"v41-evidence"
    b=json.loads((root/"benchmark.json").read_text())
    c=json.loads((root/"container.json").read_text())
    assert b["requests"]==len(b["samples_ms"])==100 and b["errors"]==0 and all(x>0 for x in b["samples_ms"])
    assert all(c[k] is True for k in ("nonroot","read_only","cap_drop_all","no_new_privileges","secret_mount_read_only","catalog_rbac"))
    manifest={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted(root.glob("*.json")) if p.name!="audit.json"}
    (root/"audit.json").write_text(json.dumps({"commit":subprocess.check_output(["git","rev-parse","HEAD"],text=True).strip(),"baseline":base,"scope":paths,"sha256":manifest,"status":"PASS","limitations":["gateway container only; JVMs run on isolated host","no production identity or TLS","no vulnerability scan in this block","no continuous Kafka bridge","no browser acceptance"]},indent=2)+"\n")
    print("V41_SCOPED_EVIDENCE_AUDIT=PASS")

if __name__=="__main__":
    main()
