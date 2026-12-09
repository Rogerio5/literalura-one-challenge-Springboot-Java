"""Laboratory Kafka bridge: at-least-once; commit source only after output ack."""
import json
import signal
from confluent_kafka import Consumer, Producer, KafkaException
from event_bridge import normalize

TOPICS={"literalura.livros.criados":"spring","literalura.v40.livros.runtime":"quarkus"}
DEST="literalura.v41.continuous"
GROUP="literalura-v41-bridge"

def run():
    running=True
    def stop(*_):
        nonlocal running
        running=False
    signal.signal(signal.SIGTERM,stop)
    signal.signal(signal.SIGINT,stop)
    c=Consumer({"bootstrap.servers":"127.0.0.1:9092","group.id":GROUP,
                "enable.auto.commit":False,"auto.offset.reset":"earliest"})
    p=Producer({"bootstrap.servers":"127.0.0.1:9092","acks":"all","enable.idempotence":True,
                "message.timeout.ms":10000})
    c.subscribe(list(TOPICS))
    try:
        while running:
            msg=c.poll(0.5)
            if msg is None:
                continue
            if msg.error():
                raise KafkaException(msg.error())
            event=normalize(TOPICS[msg.topic()],json.loads(msg.value()),msg.partition(),msg.offset())
            errors=[]
            p.produce(DEST,key=event["eventId"],value=json.dumps(event),
                      on_delivery=lambda err,_:errors.append(err) if err else None)
            if p.flush(15) or errors:
                raise RuntimeError("delivery not confirmed")
            c.commit(message=msg,asynchronous=False)
            print("V41_BRIDGE_RECORD_COMMITTED",flush=True)
    finally:
        c.close()
        p.flush(5)

if __name__=="__main__":
    run()
