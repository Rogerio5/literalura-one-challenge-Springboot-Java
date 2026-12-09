import json
import threading
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from adapter import aggregate, IntegrationError, read_catalog

class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        self.server.seen.append((self.path, self.headers.get("Authorization"), self.headers.get("X-Request-ID")))
        self.send_response(self.server.status)
        self.send_header("Content-Type", "application/json")
        if self.server.status == 302:
            self.send_header("Location", "/other")
        self.end_headers()
        self.wfile.write(json.dumps(self.server.rows).encode())
    def log_message(self, *args):
        pass

class IntegrationTests(unittest.TestCase):
    def setUp(self):
        self.servers = []
        self.urls = []
        for label in ("Spring", "Quarkus"):
            server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
            server.rows = [{"id": 1, "titulo": label}]
            server.status = 200
            server.seen = []
            thread = threading.Thread(target=server.serve_forever, daemon=True)
            thread.start()
            self.addCleanup(thread.join, 3)
            self.addCleanup(server.server_close)
            self.addCleanup(server.shutdown)
            self.servers.append(server)
            self.urls.append("http://127.0.0.1:" + str(server.server_port))
    def call(self):
        return aggregate(self.urls[0], "spring-fixture", self.urls[1], "quarkus-fixture")
    def test_aggregation_and_separate_tokens(self):
        r = self.call()
        self.assertEqual([i["source"] for i in r["items"]], ["spring", "quarkus"])
        self.assertEqual([i["id"] for i in r["items"]], [1, 1])
        for server, token in zip(self.servers, ("spring-fixture", "quarkus-fixture")):
            self.assertEqual(server.seen, [("/api/v1/livros", "Bearer " + token, r["requestId"])])
    def test_deny_shared_credential(self):
        with self.assertRaises(IntegrationError):
            aggregate(self.urls[0], "same", self.urls[1], "same")
    def test_failure_closed(self):
        self.servers[1].status = 403
        with self.assertRaises(IntegrationError):
            self.call()
    def test_redirect_denied(self):
        self.servers[0].status = 302
        with self.assertRaises(IntegrationError):
            self.call()
        self.assertEqual(len(self.servers[0].seen), 1)
    def test_invalid_contract(self):
        self.servers[1].rows = [{"id": True, "titulo": "Invalid"}]
        with self.assertRaises(IntegrationError):
            self.call()
    def test_insecure_remote_rejected(self):
        with self.assertRaises(IntegrationError):
            read_catalog("http://example.com", "fixture", "spring", "id")

if __name__ == "__main__":
    unittest.main()
