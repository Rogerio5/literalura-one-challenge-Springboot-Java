"""Loopback-only read gateway, separate short-lived JWT trust domain."""
import base64
import hashlib
import hmac
import json
import secrets
import threading
import time
import uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from adapter import IntegrationError, read_catalog

ISSUER = "literalura-v41-lab"
AUDIENCE = "literalura-v41-gateway"

def encode(value):
    return base64.urlsafe_b64encode(value).rstrip(b"=").decode("ascii")

def decode(value):
    raw = base64.b64decode(value + "=" * (-len(value) % 4), altchars=b"-_", validate=True)
    if encode(raw) != value:
        raise ValueError("noncanonical encoding")
    return raw

def issue_fixture(secret, role, ttl=120):
    """Laboratory fixture only; never exposed as a network route."""
    now = int(time.time())
    header = encode(json.dumps({"alg":"HS256","typ":"JWT"}).encode())
    claims = encode(json.dumps({"iss":ISSUER,"aud":AUDIENCE,"sub":"lab-"+role,
        "role":role,"iat":now,"nbf":now,"exp":now+ttl,"jti":str(uuid.uuid4())}).encode())
    message = header+"."+claims
    return message+"."+encode(hmac.digest(secret,message.encode(),"sha256"))

def verify(secret, value):
    try:
        if not value or len(value)>4096 or not value.startswith("Bearer "):
            raise ValueError()
        h,p,s = value[7:].split(".")
        if not hmac.compare_digest(decode(s),hmac.digest(secret,(h+"."+p).encode(),"sha256")):
            raise ValueError()
        if json.loads(decode(h)) != {"alg":"HS256","typ":"JWT"}:
            raise ValueError()
        c=json.loads(decode(p))
        now=int(time.time())
        if c["iss"]!=ISSUER or c["aud"]!=AUDIENCE or c["role"] not in ("USER","ADMIN"):
            raise ValueError()
        if not isinstance(c["sub"],str) or not c["sub"] or not isinstance(c["jti"],str):
            raise ValueError()
        uuid.UUID(c["jti"])
        if any(type(c[k]) is not int for k in ("iat","nbf","exp")):
            raise ValueError()
        if not c["iat"]<=c["nbf"]<=now<c["exp"] or not 0<c["exp"]-c["iat"]<=300:
            raise ValueError()
        return c["role"]
    except (ValueError,KeyError,TypeError,UnicodeError):
        return None

class Breaker:
    """Serializes calls per upstream; one half-open probe, no retries."""
    def __init__(self, threshold=2, cooldown=10, clock=time.monotonic):
        self.threshold=threshold
        self.cooldown=cooldown
        self.clock=clock
        self.lock=threading.Lock()
        self.failures=0
        self.until=0
    def call(self, operation):
        if not self.lock.acquire(blocking=False):
            raise IntegrationError("upstream busy")
        try:
            if self.until and self.clock()<self.until:
                raise IntegrationError("circuit open")
            try:
                value=operation()
            except IntegrationError:
                self.failures+=1
                if self.failures>=self.threshold:
                    self.until=self.clock()+self.cooldown
                raise
            self.failures=0
            self.until=0
            return value
        finally:
            self.lock.release()

def make_server(spring, quarkus, secret, port=0):
    if len(secret)<32 or spring[1]==quarkus[1]:
        raise ValueError("separate credentials and 32-byte gateway key required")
    breakers={s:Breaker() for s in ("spring","quarkus")}
    class Handler(BaseHTTPRequestHandler):
        def setup(self):
            super().setup()
            self.connection.settimeout(8)
        def log_message(self,*args):
            pass
        def reply(self,status,data,request_id,mime="application/json"):
            raw=json.dumps(data).encode() if mime=="application/json" else data
            self.send_response(status)
            self.send_header("Content-Type",mime)
            self.send_header("Content-Length",str(len(raw)))
            self.send_header("Cache-Control","no-store")
            self.send_header("X-Content-Type-Options","nosniff")
            self.send_header("X-Request-ID",request_id)
            self.send_header("Content-Security-Policy","default-src 'none'; script-src 'self'; connect-src 'self'; base-uri 'none'; frame-ancestors 'none'; form-action 'none'")
            self.end_headers()
            self.wfile.write(raw)
        def do_GET(self):
            request_id=str(uuid.uuid4())
            static={"/":"index.html","/app.js":"app.js"}
            if self.path in static:
                filename=static[self.path]
                return self.reply(200,(Path(__file__).parent/"web"/filename).read_bytes(),request_id,
                    "text/html; charset=utf-8" if filename.endswith(".html") else "application/javascript")
            if self.path not in ("/api/v41/catalog","/api/v41/admin/status"):
                return self.reply(404,{"error":"not found"},request_id)
            role=verify(secret,self.headers.get("Authorization"))
            if role is None:
                return self.reply(401,{"error":"unauthorized"},request_id)
            if self.path=="/api/v41/admin/status":
                if role!="ADMIN":
                    return self.reply(403,{"error":"forbidden"},request_id)
                return self.reply(200,{"service":"literalura-v41","mode":"read-only"},request_id)
            try:
                items=[]
                for source,(origin,token) in (("spring",spring),("quarkus",quarkus)):
                    items.extend(breakers[source].call(lambda:read_catalog(origin,token,source,request_id)))
                return self.reply(200,{"requestId":request_id,"items":items},request_id)
            except IntegrationError:
                return self.reply(503,{"error":"upstream unavailable","requestId":request_id},request_id)
        def do_POST(self):
            self.reply(405,{"error":"read only"},str(uuid.uuid4()))
        do_PUT=do_DELETE=do_PATCH=do_POST
    return ThreadingHTTPServer(("127.0.0.1",port),Handler)
