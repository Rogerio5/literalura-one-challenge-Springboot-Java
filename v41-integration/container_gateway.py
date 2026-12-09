"""Linux isolated CI only; secrets read from a temporary read-only mount."""
from pathlib import Path
from gateway import make_server

def main():
    p=Path("/run/v41")
    with make_server(("http://127.0.0.1:8082",(p/"spring").read_text().strip()),
                     ("http://127.0.0.1:8083",(p/"quarkus").read_text().strip()),
                     (p/"gateway").read_bytes(),port=8091) as server:
        server.serve_forever()

if __name__=="__main__":
    main()
