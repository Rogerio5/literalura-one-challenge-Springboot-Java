import json
import os
from pathlib import Path
import secrets
import subprocess
import time
import uuid
from real_acceptance import req, login, SPRING, QUARKUS
from gateway import issue_fixture
from confluent_kafka import Consumer, TopicPartition
from continuous_bridge import DEST, GROUP, TOPICS
from event_bridge import normalize

def main():
    keys=Path(os.environ["V41_GATEWAY_KEYS"])
    created=[]
    tokens={}
    key=secrets.token_bytes(32)
    for source,origin in (("spring",SPRING),("quarkus",QUARKUS)):
        admin,user=login(origin,"ADMIN"),login(origin,"USER")
        tokens[source]=user
        req(origin,"GET","/api/v1/livros",401)
        author=req(origin,"POST","/api/v1/autores",201,admin,{"nome":"Autor full "+source,"anoNascimento":1980})
        created.append((source,origin,admin,author["id"]))
    req(SPRING,"GET","/api/v1/livros",401,tokens["quarkus"])
    req(QUARKUS,"GET","/api/v1/livros",401,tokens["spring"])
    for name,data in (("spring",tokens["spring"].encode()),("quarkus",tokens["quarkus"].encode()),("gateway",key)):
        p=keys/name
        p.write_bytes(data)
        p.chmod(0o400)
    subprocess.run(["sudo","chown","-R","10001:10001",str(keys)],check=True)
    compose=["docker","compose","-f","v41-integration/compose.full-ci.yml"]
    subprocess.run(compose+["up","-d","--no-build","--pull","never","gateway"],check=True)
    origin="http://127.0.0.1:8091"
    for _ in range(30):
        try:
            req(origin,"GET","/api/v41/admin/status",401)
            break
        except OSError:
            time.sleep(1)
    else:
        raise RuntimeError("gateway unavailable")
    reader=Consumer({"bootstrap.servers":"127.0.0.1:9092","group.id":"v41-check-"+str(uuid.uuid4()),"auto.offset.reset":"earliest","enable.auto.commit":False})
    reader.subscribe([DEST])
    expected=[]
    try:
        for round_no in range(2):
            process=subprocess.Popen([os.environ["V41_PYTHON"],"v41-integration/continuous_bridge.py"])
            try:
                for source,base,admin,author_id in created:
                    title="Full "+source+" "+str(round_no)
                    book=req(base,"POST","/api/v1/livros",201,admin,{"titulo":title,"anoPublicacao":2020,"autor":{"id":author_id}})
                    expected.append({"source":source,"id":book["id"],"titulo":title})
                seen=[]
                end=time.monotonic()+45
                while len(seen)<2 and time.monotonic()<end:
                    assert process.poll() is None
                    msg=reader.poll(1)
                    if msg is not None:
                        assert not msg.error()
                        event=json.loads(msg.value())
                        assert event["version"]==1 and event["type"]=="LivroCriado"
                        assert event==normalize(event["source"],event["payload"],0,round_no)
                        assert msg.key().decode()==event["eventId"]
                        seen.append({"source":event["source"],"id":event["payload"]["id"],"titulo":event["payload"]["titulo"]})
                assert sorted(seen,key=lambda x:x["source"])==sorted(expected[-2:],key=lambda x:x["source"])
                end=time.monotonic()+20
                while time.monotonic()<end:
                    verifier=Consumer({"bootstrap.servers":"127.0.0.1:9092","group.id":GROUP,"enable.auto.commit":False})
                    try:
                        positions=verifier.committed([TopicPartition(t,0) for t in TOPICS],timeout=3)
                    finally:
                        verifier.close()
                    if all(p.offset==round_no+1 for p in positions):
                        break
                    time.sleep(.5)
                else:
                    raise RuntimeError("source offsets not committed")
            finally:
                process.terminate()
                process.wait(timeout=20)
                assert process.returncode==0
        assert reader.poll(2) is None
    finally:
        reader.close()
    print("V41_CONTINUOUS_KAFKA_RESTART=PASS")
    token=issue_fixture(key,"USER",300)
    result=req(origin,"GET","/api/v41/catalog",200,token)
    assert all(x in result["items"] for x in expected)
    req(origin,"GET","/api/v41/admin/status",403,token)
    req(origin,"GET","/api/v41/admin/status",200,issue_fixture(key,"ADMIN"))
    env={**os.environ,"V41_BROWSER_TOKEN":token,"V41_EXPECTED":json.dumps(expected)}
    subprocess.run(["node",str(Path(os.environ["RUNNER_TEMP"])/"v41-browser"/"browser.cjs")],env=env,check=True,timeout=45)
    print("V41_FULL_COMPOSE_REST=PASS")
    evidence=Path(os.environ["RUNNER_TEMP"])/"v41-evidence"
    (evidence/"full-acceptance.json").write_text(json.dumps({"services":5,"records":len(expected),"bridge_restart":True,"browser":True,"rbac":True},indent=2)+"\n")

if __name__=="__main__":
    main()
