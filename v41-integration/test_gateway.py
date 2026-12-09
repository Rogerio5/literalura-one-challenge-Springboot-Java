import unittest
import secrets
from gateway import issue_fixture, verify, Breaker
from adapter import IntegrationError
from event_bridge import normalize

class SecurityTests(unittest.TestCase):
    def test_valid(self):
        key=secrets.token_bytes(32)
        for role in ("USER","ADMIN"):
            self.assertEqual(verify(key,"Bearer "+issue_fixture(key,role)),role)
    def test_invalid_domain(self):
        key=secrets.token_bytes(32)
        self.assertIsNone(verify(key,"Bearer "+issue_fixture(secrets.token_bytes(32),"ADMIN")))
    def test_expired(self):
        key=secrets.token_bytes(32)
        self.assertIsNone(verify(key,"Bearer "+issue_fixture(key,"USER",-1)))
    def test_role(self):
        key=secrets.token_bytes(32)
        self.assertIsNone(verify(key,"Bearer "+issue_fixture(key,"ROOT")))
    def test_tampered(self):
        key=secrets.token_bytes(32)
        token=issue_fixture(key,"USER")
        self.assertIsNone(verify(key,"Bearer "+token+"x"))
    def test_breaker(self):
        now=[0]
        b=Breaker(clock=lambda:now[0])
        calls=[]
        def fail():
            calls.append(1)
            raise IntegrationError()
        for _ in range(3):
            with self.assertRaises(IntegrationError):
                b.call(fail)
        self.assertEqual(len(calls),2)
        now[0]=11
        self.assertEqual(b.call(lambda:"ok"),"ok")
        self.assertEqual(b.failures,0)
    def test_event_identity(self):
        p={"id":1,"titulo":"Livro","anoPublicacao":2020}
        a=normalize("spring",p,0,0)
        self.assertEqual(a,normalize("spring",p,0,0))
        self.assertNotEqual(a["eventId"],normalize("quarkus",p,0,0)["eventId"])
        self.assertNotEqual(a["eventId"],normalize("spring",p,0,1)["eventId"])
    def test_event_rejects_boolean(self):
        with self.assertRaises(ValueError):
            normalize("spring",{"id":True,"titulo":"Livro","anoPublicacao":2020},0,0)
