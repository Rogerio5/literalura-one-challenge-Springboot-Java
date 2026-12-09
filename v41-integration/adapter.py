"""Read-only integration core; trusted configuration, no public listener."""
import json
import urllib.request
import urllib.parse
import uuid

class IntegrationError(Exception):
    pass

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None

def read_catalog(origin, token, source, request_id):
    if source not in ("spring", "quarkus"):
        raise IntegrationError("invalid source")
    u = urllib.parse.urlsplit(origin)
    if (u.scheme not in ("http", "https") or not u.hostname or u.username or u.password
            or u.path not in ("", "/") or u.query or u.fragment
            or (u.scheme == "http" and u.hostname not in ("127.0.0.1", "::1", "localhost"))):
        raise IntegrationError("invalid upstream")
    if not isinstance(token, str) or not token or any(c.isspace() for c in token):
        raise IntegrationError("invalid credential")
    req = urllib.request.Request(origin.rstrip("/") + "/api/v1/livros",
        headers={"Authorization": "Bearer " + token, "Accept": "application/json",
                 "X-Request-ID": request_id})
    try:
        opener = urllib.request.build_opener(urllib.request.ProxyHandler({}), NoRedirect())
        with opener.open(req, timeout=3) as response:
            if response.status != 200 or response.headers.get_content_type() != "application/json":
                raise ValueError()
            raw = response.read(1048577)
            if len(raw) > 1048576:
                raise ValueError()
            rows = json.loads(raw)
        if not isinstance(rows, list):
            raise ValueError()
        result = []
        for row in rows:
            if not isinstance(row, dict) or type(row.get("id")) is not int or row["id"] <= 0 or not isinstance(row.get("titulo"), str) or not row["titulo"].strip():
                raise ValueError()
            result.append({"source": source, "id": row["id"], "titulo": row["titulo"]})
        return result
    except (OSError, ValueError, TypeError) as exc:
        raise IntegrationError("upstream unavailable or invalid response") from None

def aggregate(spring_origin, spring_token, quarkus_origin, quarkus_token):
    if spring_token == quarkus_token:
        raise IntegrationError("credentials must be separate")
    request_id = str(uuid.uuid4())
    return {"requestId": request_id, "items":
        read_catalog(spring_origin, spring_token, "spring", request_id) +
        read_catalog(quarkus_origin, quarkus_token, "quarkus", request_id)}
