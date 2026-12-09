"""Validate and normalize legacy event records; no durable offset management."""
import uuid

def normalize(source, payload, partition, offset):
    if source not in ("spring","quarkus") or type(partition) is not int or type(offset) is not int or min(partition,offset)<0:
        raise ValueError("invalid origin")
    if not isinstance(payload,dict) or set(payload)!={"id","titulo","anoPublicacao"}:
        raise ValueError("invalid shape")
    if type(payload["id"]) is not int or payload["id"]<=0 or type(payload["anoPublicacao"]) is not int or payload["anoPublicacao"]<1000:
        raise ValueError("invalid data")
    if not isinstance(payload["titulo"],str) or not 1<=len(payload["titulo"])<=200 or not payload["titulo"].strip():
        raise ValueError("invalid title")
    return {"version":1,"source":source,"eventId":str(uuid.uuid5(uuid.NAMESPACE_URL,
        "literalura-v41:"+source+":"+str(partition)+":"+str(offset))),
        "type":"LivroCriado","payload":payload.copy()}
