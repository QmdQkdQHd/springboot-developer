"""Run the selected real IntelliJ JUnit configuration and photograph its test tree."""
import csv
import io
import os
from pathlib import Path
import re
import subprocess
import time

work = Path(os.environ["RUNNER_TEMP"])
capture = work / "idea-screen.png"

def output(*args):
    return subprocess.run(args, text=True, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL).stdout

def action(*args):
    subprocess.run(args, check=False, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def snapshot():
    subprocess.run(["import", "-window", "root", str(capture)], check=True)
    result = output("tesseract", str(capture), "stdout", "--psm", "11", "-l", "eng", "tsv")
    groups = {}
    for word in csv.DictReader(io.StringIO(result), delimiter="\t"):
        if word.get("level") != "5" or not word.get("text", "").strip():
            continue
        key = tuple(word[x] for x in ("block_num", "par_num", "line_num"))
        groups.setdefault(key, []).append(word)
    lines = []
    for words in groups.values():
        line = " ".join(word["text"] for word in words)
        x = int(words[0]["left"]) + int(words[0]["width"]) // 2
        y = int(words[0]["top"]) + int(words[0]["height"]) // 2
        lines.append((line, str(x), str(y)))
    return lines

passed = re.compile(r"(?:tests?\s+passed\W{0,4}5(?:\s+of\s+5)?|5\s+(?:of\s+5\s+)?tests?\s+passed)", re.I)
started = 0
last_launch = 0
main = None
until = time.monotonic() + 260
while time.monotonic() < until:
    windows = output("wmctrl", "-l")
    if not windows.strip():
        time.sleep(3)
        continue
    lines = snapshot()
    screen = " | ".join(t for t, _, _ in lines)
    print("Window:", " / ".join(s.split(None, 3)[-1] for s in windows.splitlines()),
          "Visible:", screen[:550], flush=True)
    for label, x, y in lines:
        if passed.search(label):
            tree = next((v for v in lines if re.search(r"Test Results|Test Root", v[0], re.I)), None)
            if tree:
                action("xdotool", "mousemove", tree[1], tree[2], "click", "1", "key", "Home", "KP_Multiply")
            action("xdotool", "mousemove", "1510", "140")
            time.sleep(1)
            snapshot()
            dest = Path("idea-evidence")
            dest.mkdir(exist_ok=True)
            (dest / "IntelliJ_Run.png").write_bytes(capture.read_bytes())
            print("IntelliJ Run window:", label, flush=True)
            raise SystemExit(0)
    dismissed = False
    for label, x, y in lines:
        if re.fullmatch(r"(Skip Import|Don't Import|Do not Import|Skip for Now|Don't Send|Don't send|Trust Project|Continue without importing|Close Tip)", label, re.I):
            action("xdotool", "mousemove", x, y, "click", "1")
            dismissed = True
            time.sleep(2)
            break
    if dismissed:
        continue
    if re.search(r"user agreement|license agreement", screen, re.I):
        raise RuntimeError("The IDE shows a user agreement and awaits manual interaction.")
    for window in windows.splitlines():
        if "Blog-API" in window or "BlogApiControllerTest" in window:
            main = window.split()[0]
            break
    now = time.monotonic()
    if main and (started == 0 or (now - last_launch > 48 and started < 3 and not re.search("running tests|tests failed|tests passed", screen, re.I))):
        action("wmctrl", "-ir", main, "-b", "add,maximized_vert,maximized_horz")
        action("wmctrl", "-ia", main)
        time.sleep(1)
        action("xdotool", "key", "Escape", "shift+F10")
        started += 1
        last_launch = now
        print("Invoked Run selected configuration", started, flush=True)
    time.sleep(4)
raise RuntimeError("Could not confirm five passed tests from the IntelliJ Run window.")
