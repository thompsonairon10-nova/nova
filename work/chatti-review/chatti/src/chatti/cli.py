from __future__ import annotations
import argparse, sys, time
from pathlib import Path
from chatti.adapter import ChattiHttpBridge, ChattiUniversalAdapter

def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="chatti")
    sub = parser.add_subparsers(dest="command", required=True)
    srv = sub.add_parser("serve")
    srv.add_argument("--host", default="0.0.0.0")
    srv.add_argument("--port", type=int, default=8765)
    srv.add_argument("--export-dir", type=Path, default=Path("exports"))
    args = parser.parse_args(argv)
    if args.command == "serve":
        bridge = ChattiHttpBridge(ChattiUniversalAdapter("chatti", export_root=args.export_dir), host=args.host, port=args.port)
        url = bridge.start()
        print(f"Chatti runtime listening at {url} (zero API keys stored)")
        try:
            while True: time.sleep(1)
        except KeyboardInterrupt:
            bridge.stop()
    return 0

if __name__ == "__main__":
    sys.exit(main())
