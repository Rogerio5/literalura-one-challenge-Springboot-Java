"""CI-only acceptance against two real JVMs and an isolated Kafka broker."""
import json
import os
import subprocess
import urllib.request
import urllib.error
import uuid
from adapter import aggregate

SPRING = "http://127.0.0.1:8082"
QUARKUS = "http://127.0.0.1:8083"

def req(origin, method, path, expected, token=None, body=None):
    headers = {"Accept": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    if body is not None:
        headers["Content-Type"] = "application/json"
    request = urllib.request.Request(origin+path, method=method, headers=headers,
        data=json.dumps(body).encode() if body is not None else None)
    try:
        with urllib.request.urlopen(request, timeout=10) as response:
            status, data = response.status, response.read()
    except urllib.error.HTTPError as response:
        status, data = response.code, response.read()
    assert status == expected, (origin, method, path, status, expected)
    return json.loads(data) if data else None

def login(origin, role):
    return req(origin, "POST", "/api/v1/auth/login", 200, body={
        "username": os.environ["V40_"+role+"_USERNAME"],
        "password": os.environ["V40_"+role+"_PASSWORD"]})["accessToken"]

def main():
    prefix = str(uuid.uuid4())
    tokens = {}
    created = []
    for source, origin in (("spring", SPRING), ("quarkus", QUARKUS)):
        admin, user = login(origin, "ADMIN"), login(origin, "USER")
        tokens[source] = user
        req(origin, "GET", "/api/v1/livros", 401)
        req(origin, "POST", "/api/v1/autores", 403, user, {"nome":"Denied","anoNascimento":1980})
        author = req(origin, "POST", "/api/v1/autores", 201, admin, {"nome":"Autor "+source,"anoNascimento":1980})
        title = prefix+" "+source
        book = req(origin, "POST", "/api/v1/livros", 201, admin, {"titulo":title,"anoPublicacao":2020,"autor":{"id":author["id"]}})
        created.append((source, book["id"], title))
    req(SPRING,"GET","/api/v1/livros",401,tokens["quarkus"])
    req(QUARKUS,"GET","/api/v1/livros",401,tokens["spring"])
    result=aggregate(SPRING,tokens["spring"],QUARKUS,tokens["quarkus"])
    for source, book_id, title in created:
        assert {"source":source,"id":book_id,"titulo":title} in result["items"]
    print("V41_REAL_REST_AGGREGATION=PASS")
    print("V41_REAL_JWT_DOMAIN_ISOLATION=PASS")
    for (source, book_id, title), topic in zip(created,("literalura.livros.criados","literalura.v40.livros.runtime")):
        raw=subprocess.run(["docker","exec","literalura-v40-ci-kafka","/opt/kafka/bin/kafka-console-consumer.sh","--bootstrap-server","localhost:9092","--topic",topic,"--from-beginning","--max-messages","1","--timeout-ms","20000"],capture_output=True,text=True,timeout=40,check=True)
        assert json.loads(raw.stdout.strip())=={"id":book_id,"titulo":title,"anoPublicacao":2020}
    print("V41_REAL_KAFKA_SOURCE_EVENTS=PASS")
    from gateway import make_server, issue_fixture
    import secrets, threading
    secret=secrets.token_bytes(32)
    server=make_server((SPRING,tokens["spring"]),(QUARKUS,tokens["quarkus"]),secret)
    thread=threading.Thread(target=server.serve_forever,daemon=True)
    thread.start()
    try:
        origin="http://127.0.0.1:"+str(server.server_port)
        user=issue_fixture(secret,"USER")
        admin=issue_fixture(secret,"ADMIN")
        req(origin,"GET","/api/v41/catalog",401)
        req(origin,"GET","/api/v41/catalog",401,tokens["spring"])
        req(origin,"GET","/api/v41/catalog",401,tokens["quarkus"])
        req(origin,"GET","/api/v41/admin/status",403,user)
        req(origin,"GET","/api/v41/admin/status",200,admin)
        req(origin,"POST","/api/v41/catalog",405,admin)
        result=req(origin,"GET","/api/v41/catalog",200,user)
        for source, book_id, title in created:
            assert {"source":source,"id":book_id,"titulo":title} in result["items"]
        with urllib.request.urlopen(origin+"/",timeout=3) as page:
            assert b"Cat" in page.read()
            assert page.headers["Cache-Control"]=="no-store"
        with urllib.request.urlopen(origin+"/app.js",timeout=3) as script:
            assert b"textContent" in script.read()
        print("V41_GATEWAY_REAL_RBAC=PASS")
        print("V41_GATEWAY_REAL_CATALOG=PASS")
        print("V41_FRONTEND_HTTP_ACCEPTANCE=PASS")
    finally:
        server.shutdown()
        server.server_close()
        thread.join(3)
    from event_bridge import normalize
    broker=["docker","exec","literalura-v40-ci-kafka"]
    cli="/opt/kafka/bin/"
    topic="literalura.v41.catalog.normalized"
    subprocess.run(broker+[cli+"kafka-topics.sh","--bootstrap-server","localhost:9092","--create","--if-not-exists","--topic",topic,"--partitions","1","--replication-factor","1"],check=True,timeout=30,capture_output=True)
    expected=[normalize(source,{"id":book_id,"titulo":title,"anoPublicacao":2020},0,0) for source,book_id,title in created]
    subprocess.run(["docker","exec","-i","literalura-v40-ci-kafka",cli+"kafka-console-producer.sh","--bootstrap-server","localhost:9092","--topic",topic,"--producer-property","acks=all"],input="\n".join(json.dumps(x) for x in expected)+"\n",text=True,check=True,timeout=40,capture_output=True)
    received=subprocess.run(broker+[cli+"kafka-console-consumer.sh","--bootstrap-server","localhost:9092","--topic",topic,"--from-beginning","--max-messages","2","--timeout-ms","20000"],capture_output=True,text=True,check=True,timeout=40)
    assert [json.loads(x) for x in received.stdout.splitlines()]==expected
    print("V41_KAFKA_NORMALIZED_BROKER=PASS")
    from container_acceptance import run as container_run
    container_run(tokens,created)
    print("V41_REAL_ACCEPTANCE=PASS")

if __name__=="__main__":
    main()
