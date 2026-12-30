#!/usr/bin/env python3
"""Nova UI endpoint health watchdog. Voice-loop auto-start was removed.

Runs every 60s via LaunchAgent to check and, if needed, heal the local UI
server. It never launches, restarts, or manages a live voice loop.
"""
import json
import os
import subprocess
import sys
import time
import urllib.request

HOME = os.path.expanduser("~")
NOVA = os.path.join(HOME, "nova")
UI_URL = "http://127.0.0.1:17661/api/status"

def heal_ui():
    try:
        with urllib.request.urlopen(UI_URL, timeout=5) as r:
            if r.status == 200:
                return True
    except Exception:
        pass
    log("LLM/UI endpoint down — relaunching ui/server.py")
    try:
        with open("/tmp/nova-ui-server.log", "ab") as lf:
            subprocess.Popen(["python3", os.path.join(NOVA, "ui", "server.py")], cwd=NOVA,
                             stdout=lf, stderr=subprocess.STDOUT, start_new_session=True)
        time.sleep(3)
        with urllib.request.urlopen(UI_URL, timeout=5) as r:
            healed = r.status == 200
        log(f"ui/server.py heal: {'ok' if healed else 'still down'}")
        return healed
    except Exception as e:
        log(f"ui heal failed: {e}")
        return False


def main():
    status = {"loop": "manual-only (terminal auto-start removed)", "endpoint": "unknown", "actions": []}
    try:
        with urllib.request.urlopen(UI_URL, timeout=5) as response:
            status["endpoint"] = "up" if response.status == 200 else f"http{response.status}"
    except Exception:
        status["endpoint"] = "down"
        if heal_ui():
            status["actions"].append("restarted ui/server.py")
            status["endpoint"] = "healed"
    print(json.dumps(status))
    return 0

if __name__ == "__main__":
    sys.exit(main())
